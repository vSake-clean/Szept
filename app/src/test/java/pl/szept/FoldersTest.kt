package pl.szept

import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.printToString
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import pl.szept.core.ChatFolders
import pl.szept.crypto.Crypto
import pl.szept.crypto.hex
import pl.szept.data.Chat
import pl.szept.data.Kind
import pl.szept.data.Message
import pl.szept.data.St
import pl.szept.data.dmChatId
import pl.szept.ui.MainActivity

/** Foldery rozmów (3.5.1): gotowe filtry, własne foldery, pasek nad listą rozmów. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w360dp-h800dp")
class FoldersTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    init { pl.szept.ui.UiPrefs.reload(RuntimeEnvironment.getApplication()) }

    /** Rdzeń tego testu przestaje działać w tle (połączenia z przekaźnikami nie obciążają kolejnych testów). */
    @After fun stopCore() { try { App.real.stop() } catch (_: Exception) {} }

    private fun chat(id: String, group: Boolean, unread: Int, muted: Boolean = false) =
        Chat(id, group, if (group) null else id, id, 0, "", unread, 0, 10, muted)

    @Test
    fun foldersLogic() {
        val prefs = RuntimeEnvironment.getApplication().getSharedPreferences("folders_test_${System.nanoTime()}", 0)
        val f = ChatFolders(prefs)
        val chats = listOf(chat("d:a", false, 2), chat("d:b", false, 0), chat("g:x", true, 5), chat("g:y", true, 1, muted = true))
        assertEquals(4, ChatFolders.filter(chats, ChatFolders.ALL, emptyList()).size)
        assertEquals(listOf("d:a", "g:x", "g:y"), ChatFolders.filter(chats, ChatFolders.UNREAD, emptyList()).map { it.id })
        assertEquals(listOf("d:a", "d:b"), ChatFolders.filter(chats, ChatFolders.DIRECT, emptyList()).map { it.id })
        assertEquals(listOf("g:x", "g:y"), ChatFolders.filter(chats, ChatFolders.GROUPS, emptyList()).map { it.id })
        assertEquals("wyciszone się nie liczą", 5, ChatFolders.unread(chats, ChatFolders.GROUPS, emptyList()))

        val work = f.create("  Praca  ", setOf("d:b", "g:x"))!!
        val family = f.create("Rodzina", setOf("d:a"))!!
        assertEquals(listOf("Praca", "Rodzina"), f.folders.value.map { it.name })
        assertEquals(listOf("d:b", "g:x"), ChatFolders.filter(chats, work, f.folders.value).map { it.id })
        assertEquals(5, ChatFolders.unread(chats, work, f.folders.value))

        // z menu rozmowy: „g:y” do obu folderów, potem tylko do Rodziny
        f.setChatFolders("g:y", setOf(work, family))
        assertEquals(setOf(work, family), f.foldersOf("g:y"))
        f.setChatFolders("g:y", setOf(family))
        assertEquals(setOf(family), f.foldersOf("g:y"))

        f.update(work, "Biuro", setOf("d:b"))
        f.move(family, -1)
        assertEquals(listOf("Rodzina", "Biuro"), f.folders.value.map { it.name })
        f.prune(setOf("d:a", "d:b"))
        assertEquals(setOf("d:a"), f.folders.value.first { it.id == family }.chats)

        // po ponownym uruchomieniu wszystko na miejscu
        val again = ChatFolders(prefs)
        assertEquals(f.folders.value, again.folders.value)
        f.delete(family)
        assertEquals(listOf("Biuro"), f.folders.value.map { it.name })
        // nieistniejący folder = wszystkie rozmowy (np. usunięty w międzyczasie)
        assertEquals(4, ChatFolders.filter(chats, "fnieznany", f.folders.value).size)
        assertEquals(null, f.create("   ", emptySet()))
    }

    private fun waitText(t: String, timeout: Long = 10_000) {
        val end = System.currentTimeMillis() + timeout
        while (System.currentTimeMillis() < end) {
            rule.waitForIdle()
            if (rule.onAllNodesWithText(t, substring = true).fetchSemanticsNodes().isNotEmpty()) return
            Thread.sleep(150)
        }
        println("BRAK TEKSTU: $t\n" + rule.onAllNodes(androidx.compose.ui.test.isRoot(), useUnmergedTree = true).printToString(Int.MAX_VALUE))
        throw AssertionError("Brak tekstu: $t")
    }

    private fun waitGone(t: String, timeout: Long = 10_000) {
        val end = System.currentTimeMillis() + timeout
        while (System.currentTimeMillis() < end) {
            rule.waitForIdle()
            if (rule.onAllNodesWithText(t).fetchSemanticsNodes().isEmpty()) return
            Thread.sleep(150)
        }
        throw AssertionError("Nadal widać: $t")
    }

    @Test
    fun folderBarOnHome() {
        waitText("Zaczynamy")
        rule.onNode(hasText("Twoje imię", substring = true)).performTextInput("Tester")
        rule.onNodeWithText("Zaczynamy").performClick()
        waitText("Nie masz jeszcze rozmów")
        val core = App.core
        val now = System.currentTimeMillis()
        val kasia = Crypto.publicKey(Crypto.newPrivateKey()).hex()
        val tomek = Crypto.publicKey(Crypto.newPrivateKey()).hex()
        core.addContact(kasia, "Kasia"); core.addContact(tomek, "Tomek")
        core.db.insertMessage(Message("k1", dmChatId(kasia), kasia, now, Kind.TEXT, "Masz chwilę?", null, null, St.RECEIVED, 0, 0, 0, 0, 0, false))
        core.db.touchChat(dmChatId(kasia), now, "Masz chwilę?", true)
        core.db.insertMessage(Message("t1", dmChatId(tomek), core.myPub, now - 1000, Kind.TEXT, "Raport gotowy", null, null, St.SENT, 0, 0, 0, 0, 0, true))
        core.db.touchChat(dmChatId(tomek), now - 1000, "Raport gotowy", false)
        waitText("Kasia"); waitText("Tomek")
        waitText("Nieprzeczytane")

        // gotowy filtr: tylko nieprzeczytane
        rule.onNodeWithText("Nieprzeczytane", substring = true).performClick()
        waitGone("Tomek")
        waitText("Kasia")

        // okno nowego folderu się otwiera i zamyka (bez pisania — klawiatura w oknie dialogowym psuje kolejne testy Robolectric)
        rule.onNodeWithContentDescription("Nowy folder").performClick()
        waitText("Nazwa, np. Rodzina, Praca")
        rule.onNodeWithText("Anuluj").performClick()
        waitGone("Nazwa, np. Rodzina, Praca")

        // własny folder „Praca” z Tomkiem: pojawia się na pasku, po wybraniu widać tylko Tomka
        core.chatFolders.create("Praca", setOf(dmChatId(tomek)))
        waitText("Praca")
        rule.onNodeWithText("Praca").performClick()
        waitGone("Kasia")
        waitText("Tomek")
        val folders = core.chatFolders.folders.value
        assertEquals(1, folders.size)
        assertTrue(dmChatId(tomek) in folders[0].chats)

        // z powrotem wszystkie
        rule.onNodeWithText("Wszystkie").performClick()
        waitText("Kasia"); waitText("Tomek")
    }
}
