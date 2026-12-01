package pl.szept.core

import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import org.json.JSONArray
import org.json.JSONObject
import pl.szept.crypto.Crypto
import pl.szept.crypto.hex
import pl.szept.data.Chat

/**
 * Foldery rozmów (od 3.5.1): pasek nad listą rozmów z gotowymi filtrami (Wszystkie, Nieprzeczytane, Prywatne, Grupy)
 * i własnymi folderami (np. Rodzina, Praca) z wybranymi rozmowami.
 *
 * Trzymane w ustawieniach konta (osobno dla fałszywego PIN-u) — trafiają do kopii zapasowej, nie wychodzą z telefonu.
 */
class ChatFolders(private val prefs: SharedPreferences) {
    data class Folder(val id: String, val name: String, val chats: Set<String>)

    companion object {
        const val ALL = "all"
        const val UNREAD = "unread"
        const val DIRECT = "dm"
        const val GROUPS = "groups"
        const val MAX_FOLDERS = 20
        const val MAX_NAME = 24

        /** Rozmowy widoczne w filtrze/folderze [key] (spośród już przefiltrowanych: bez archiwum i ukrytych). */
        fun filter(chats: List<Chat>, key: String, folders: List<Folder>): List<Chat> = when (key) {
            ALL -> chats
            UNREAD -> chats.filter { it.unread > 0 }
            DIRECT -> chats.filter { !it.isGroup }
            GROUPS -> chats.filter { it.isGroup }
            else -> folders.firstOrNull { it.id == key }?.let { f -> chats.filter { it.id in f.chats } } ?: chats
        }

        /** Liczba nieprzeczytanych wiadomości w filtrze/folderze (do plakietki na pasku; wyciszone się nie liczą). */
        fun unread(chats: List<Chat>, key: String, folders: List<Folder>): Int =
            filter(chats, key, folders).filter { !it.muted }.sumOf { it.unread }
    }

    val folders = MutableStateFlow(load())

    /** Czy pokazywać pasek folderów nad listą rozmów (domyślnie tak). */
    val barOn = MutableStateFlow(prefs.getBoolean("folders_bar", true))

    fun setBarOn(on: Boolean) { prefs.edit().putBoolean("folders_bar", on).apply(); barOn.value = on }

    private fun load(): List<Folder> = try {
        val a = JSONArray(prefs.getString("folders", "[]") ?: "[]")
        (0 until a.length()).mapNotNull { i ->
            val o = a.optJSONObject(i) ?: return@mapNotNull null
            val c = o.optJSONArray("c") ?: JSONArray()
            Folder(o.optString("id").ifEmpty { return@mapNotNull null }, o.optString("n").take(MAX_NAME),
                (0 until c.length()).map { c.optString(it) }.filter { it.isNotEmpty() }.toSet())
        }
    } catch (e: Exception) { emptyList() }

    private fun save(list: List<Folder>) {
        val a = JSONArray()
        list.forEach { f -> a.put(JSONObject().put("id", f.id).put("n", f.name).put("c", JSONArray(f.chats.toList()))) }
        prefs.edit().putString("folders", a.toString()).apply()
        folders.value = list
    }

    /** Nowy folder z rozmowami [chats]. Zwraca jego id (null, gdy pusta nazwa albo za dużo folderów). */
    @Synchronized
    fun create(name: String, chats: Set<String>): String? {
        val n = name.trim().take(MAX_NAME)
        if (n.isEmpty() || folders.value.size >= MAX_FOLDERS) return null
        val id = "f" + Crypto.randomBytes(5).hex()
        save(folders.value + Folder(id, n, chats))
        return id
    }

    /** Zmienia nazwę i/lub skład folderu. */
    @Synchronized
    fun update(id: String, name: String, chats: Set<String>) {
        val n = name.trim().take(MAX_NAME)
        if (n.isEmpty()) return
        save(folders.value.map { if (it.id == id) Folder(id, n, chats) else it })
    }

    @Synchronized
    fun delete(id: String) = save(folders.value.filter { it.id != id })

    /** Przesuwa folder na pasku o [delta] miejsc (−1 = w lewo). */
    @Synchronized
    fun move(id: String, delta: Int) {
        val l = folders.value.toMutableList()
        val i = l.indexOfFirst { it.id == id }
        if (i < 0) return
        val j = (i + delta).coerceIn(0, l.lastIndex)
        if (i == j) return
        l.add(j, l.removeAt(i))
        save(l)
    }

    /** Foldery, w których jest rozmowa. */
    fun foldersOf(chatId: String): Set<String> = folders.value.filter { chatId in it.chats }.map { it.id }.toSet()

    /** Ustawia, w których folderach jest rozmowa (z menu rozmowy). */
    @Synchronized
    fun setChatFolders(chatId: String, ids: Set<String>) =
        save(folders.value.map { f -> if (f.id in ids) f.copy(chats = f.chats + chatId) else f.copy(chats = f.chats - chatId) })

    /** Usuwa z folderów rozmowy, których już nie ma (np. usunięte). */
    @Synchronized
    fun prune(existing: Set<String>) {
        val cur = folders.value
        val next = cur.map { f -> f.copy(chats = f.chats.filter { it in existing }.toSet()) }
        if (next != cur) save(next)
    }
}
