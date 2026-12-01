# Co nowego w Szepcie

Każda nowa wersja dopisuje tu (i w aplikacji: Ustawienia → Co nowego) swój numer i zmiany.

## 3.5.1
- Foldery rozmów: nad listą są filtry Wszystkie, Nieprzeczytane, Prywatne i Grupy oraz Twoje foldery (np. Rodzina, Praca) z liczbą nieprzeczytanych. Nowy folder tworzysz przyciskiem „+”, rozmowę dodajesz, przytrzymując ją na liście, a pasek wyłączysz w menu → Foldery rozmów.

## 3.5
- Aktualizacje różnicowe: kto ma już Szepta 3.5 lub nowszego, przy następnej aktualizacji pobiera tylko zmiany (łatkę) — np. ok. 4 MB zamiast 32 MB. Telefon składa z niej nowy plik i sprawdza jego sumę; gdy coś się nie zgadza, pobiera cały plik.
- Serwery plików (Blossom): zdjęcia, filmy, pliki i aktualizacje idą zaszyfrowane w całości na serwer plików Nostr i pobierają się jednym pobraniem — szybciej i pewniej niż paczkami. Gdy wszyscy odbiorcy mają 3.5, paczki na przekaźniki w ogóle nie idą; gdy serwer zawiedzie, plik schodzi z przekaźników jak dotąd.
- Tor (przez aplikację Orbot): przekaźniki i serwery plików nie widzą Twojego adresu IP. Rozmowy głosowe i wideo idą wtedy tylko przez serwer TURN. Włączysz w Ustawieniach → Połączenie i bateria.
- Rozmowy wideo: obraz w obrazie — gdy wychodzisz z aplikacji, rozmowa zostaje w małym okienku — oraz udostępnianie ekranu (przycisk „Ekran”).
- Naklejki: własne paczki ze zdjęć i GIF-ów (spinacz → Naklejka), wysyłane bez dymka. Naklejkę z rozmowy dodasz do swoich, przytrzymując ją.
- Podgląd linków: tytuł, opis i obrazek strony pobiera nadawca i wysyła razem z wiadomością — odbiorca niczego nie pobiera, więc strona nie wie, że dostał link.
- Pliki: przycisk „Zapisz w Pobranych” (z prawdziwą nazwą pliku), „Otwórz w…”, lepsze rozpoznawanie typu pliku (PDF, dokumenty, archiwa), plik czasowy znów się otwiera, a dotknięcie zawieszonego pobierania zaczyna je od nowa.

## 3.4.3
- Wysyłka nie wisi już na 100%: gdy odbiorcy mają plik, zapasowa kopia odpuszcza przekaźnik, który każe zwolnić, i wysyłka się kończy.
- Panel administratora: wysłane aktualizacje są w osobnej części „Wysłane ✓” z numerem wersji, a „W toku” pokazuje tylko to, na co odbiorcy jeszcze czekają.
- Godzina „odpoczywa do …” odświeża się na bieżąco, a przekaźnik po 10 minutach spokoju zaczyna od czystej karty.

## 3.4.2
- Grzeczniejsza wysyłka dużych plików: jeden plik naraz na przekaźnik, mniej paczek jednocześnie, zwalnianie, gdy przekaźnik o to prosi („slow down”), i przerwa, gdy dalej narzeka — przekaźniki nie blokują już telefonu za zbyt szybkie wysyłanie.
- Przekaźnik, który zablokował telefon albo ma pełny dysk, jest omijany przez kilka godzin, a jego część pliku od razu przejmują inne.
- Przekaźniki bez połączenia nie dostają części pliku.
- Zapasowe kopie (po „wysłane”) idą tylko wtedy, gdy przekaźnik nie narzeka.
- „W toku” pokazuje, który przekaźnik odpoczywa albo jest omijany i do której godziny.

## 3.4.1
- Wysyłka aktualizacji z panelu administratora nie staje: przekaźnik, który nie odpowiada albo odmawia, oddaje swoją część innym, a po chwilowym błędzie wysyłka sama rusza dalej.
- Ponowne „Wyślij aktualizację” tej samej wersji dopisuje odbiorców do trwającej wysyłki, zamiast wgrywać plik drugi raz. Gdy plik jest już wysłany, kolejne osoby dostają go od razu.
- „Wymuś aktualizację” korzysta z pliku tej samej wersji, który już się wysyła albo jest wysłany.
- „W toku” pokazuje procent, stan każdego przekaźnika (ile paczek, ostatni błąd) i przycisk „Anuluj”; lista nie znika po ponownym uruchomieniu aplikacji.
- Szybka wysyłka robi 2 kopie zamiast 3 (mniej danych), a zapasowa kopia idzie od końca pliku — całość jest gotowa szybciej.
- Poprawiony podwójny licznik, np. „Odbiorcy: 3 3 osoby”.

## 3.4
- Wybór języka: polski 🇵🇱 albo English (flaga Anglii) — cały Szept, łącznie z grami i powiadomieniami. Po instalacji kreator startuje w języku telefonu.
- Kreator pierwszego uruchomienia zaczyna się od języka, a potem prowadzi przez wygląd. Po tej aktualizacji każdy zobaczy go jeszcze raz — konto, nazwa, ID, rozmowy i grupy zostają bez zmian.
- Ustawienia → „Kreator: język i wygląd” otwiera ten sam ekran co przy pierwszym uruchomieniu, a „Język / Language” zmienia język od razu.
- Przy nowej instalacji najpierw wybierasz język i wygląd, a dopiero potem zakładasz konto.

## 3.3.5
- Aktualizacje i duże pliki pobierają się do końca. Wcześniej przekaźnik oddawał najwyżej 500 kawałków pliku naraz, więc aktualizacja 3.3.4 (ponad 1100 kawałków) stawała w połowie i nie dało się jej zainstalować.
- Plik jest teraz rozkładany na kilka przekaźników tak, żeby każdy oddał swoją część w całości — działa to także u osób, które mają jeszcze starszą wersję Szepta.
- Pobieranie pyta o konkretne kawałki pliku i każdy bierze tylko z jednego przekaźnika: szybciej i bez ściągania tego samego kilka razy.
- Szybka wysyłka ⚡ (Ustawienia → Połączenie i bateria, albo „⚡ Szybko” przy wysyłaniu zdjęcia, filmu, GIF-a i aktualizacji): pliki idą naraz na wszystkie przekaźniki i więcej kawałków jednocześnie. Domyślnie włączona na Wi-Fi, a wyłączona na danych komórkowych; gdy raz ją włączysz, zostaje włączona.
- Mniejszy plik aplikacji (ok. 33 MB zamiast 51 MB) — bez niepotrzebnych bibliotek dla procesorów x86.
- Wymuszona aktualizacja pobiera się także przy ustawieniu „Tylko przez Wi-Fi”, a gdy coś nie idzie, przycisk „Pobierz ze strony” otwiera plik nowej wersji w internecie.
- Kod bezpieczeństwa rozmowy (profil osoby): 60 cyfr, takich samych u was obojga. Porównajcie je na żywo albo zeskanujcie nawzajem kody QR — zgodny kod oznacza, że nikt nie podmienił klucza.
- Przekaźniki, które nie przechowują plików, są pomijane przy wysyłce zdjęć i filmów.

## 3.3.4
- Mniej zużytego internetu: w Ustawieniach → Połączenie i bateria wybierzesz, kiedy pobierać zdjęcia, filmy i pliki — zawsze, tylko przez Wi-Fi albo dopiero po dotknięciu.
- Oszczędniejsza wysyłka mediów (na mniej przekaźników) i pobieranie, które nie ściąga tego samego pliku po kilka razy z różnych serwerów.
- Status „aktywny” wysyłany rzadziej i tylko do osób, z którymi ostatnio była rozmowa — mniej ruchu w tle.
- Liquid Glass bliżej oryginału: łagodne „ciągłe” rogi szkła (squircle), naturalniejszy błysk światła w narożniku i delikatniejszy, większy cień.

## 3.3.3
- Liquid Glass i Liquid Glass Niebo są dużo bardziej szklane: kolorowa poświata (albo niebo) pod całą aplikacją, rozmowy na liście jako szklane karty ze świetlistymi krawędziami, szklane dymki rozmówcy, chipy i banery.
- Pływający szklany pasek na dole listy rozmów: pole „Szukaj” i przycisk nowej rozmowy; u góry szklane menu i kapsułka z kodem i dodawaniem kontaktu.
- Liquid Glass Niebo: niebo na każdym ekranie, białe napisy i przydymione szkło, przez które prześwituje niebo.
- Mocniejsze załamanie światła przy krawędziach szkła, jaśniejsze odblaski w ciemnym motywie i półprzezroczyste okna nad rozmytym tłem.

## 3.3.2
- Usunięte „Iskry przy dotknięciu” — w miejscu dotknięcia nic już się nie pojawia, w żadnym stylu.
- Liquid Glass w ciemnym motywie: na liście rozmów znów widać nazwy osób i podpis „Twoja relacja” (wcześniej były czarne na czarnym tle). Ta sama poprawka obejmuje inne ekrany bez własnego tła.

## 3.3.1
- Animacje działają także wtedy, gdy telefon ma je wyłączone (opcje programisty, „Usuń animacje”, oszczędzanie energii) — o ruchu w Szepcie decyduje przełącznik w aplikacji. Kto woli jak w telefonie, włączy „Wyłączaj razem z telefonem” w Animacjach.
- Żywy podgląd ruchu w kreatorze i w Animacjach: przejście między ekranami, wjazd wiadomości i dotknięcie przycisku odtwarzają się same, w charakterze wybranego stylu.
- Wyraźna sprężystość: przejścia między ekranami w stylach sprężystych (m.in. Liquid Glass, Expressive Pop, „Zabawny”) odbijają się na końcu ruchu.
- Liquid Glass: szewron „wstecz” jest wyśrodkowany w szklanym kółku, przyciski stoją na wysokości awatara, tytuł nie wchodzi pod przyciski, a na liście rozmów menu jest po lewej, szukanie i nowa rozmowa po prawej.
- Liquid Glass: odblask na krawędzi szkła przesuwa się, gdy przechylasz telefon.
- Wiadomość do wielu: po wysłaniu Szept wraca tylko z ekranu wysyłki — nie zamyka ekranu, który zdążyłeś otworzyć w międzyczasie.

## 3.3
- 23 style wyglądu wzorowane na prawdziwych telefonach, komunikatorach i komputerach — w grupach: klasyczny, telefony i nakładki, komunikatory i aplikacje, komputery i inne (Ustawienia → Styl i animacje). Nazwy opisują wygląd, np. „Liquid Glass”, „Hyper Minimal”, „One Flow”, „Material You”, „Nothing Dot”, „Clean Messaging”.
- Każdy styl ma własny układ jak w oryginale: pasek rozmowy, pole wiadomości (szklana kapsułka, rząd ikon z „Aa” i kciukiem, płaski pasek ze spinaczem, okno z przyciskiem „Wyślij”…), listę rozmów (duży tytuł, wspólna karta, wielki nagłówek, napis-logo) i przycisk nowej rozmowy.
- Liquid Glass: prawdziwe szkło — przyciski i pole wiadomości rozmywają i załamują treść pod spodem (Android 12+), a rozmowa przewija się pod pływającymi paskami.
- Dymki w seriach: ogonek tylko przy ostatniej wiadomości (albo „uszko” przy pierwszej), mniejsze odstępy w serii, gradient zależny od miejsca na ekranie, awatar przy dymkach rozmówcy i czat bez dymków w stylu serwerowym.
- Animacje: każdy styl porusza się po swojemu (przejścia, menu, okna, kliknięcia, wjazd wiadomości). Główny przełącznik, charakter ruchu i tempo, a w „Animacjach zaawansowanych” 21 animacji do osobnego wyłączania.
- Menu i okna dialogowe w stylu: wyrastają z przycisku, wysuwają się albo wjeżdżają od dołu; okna mają rozmyte tło.
- Kreator wyglądu po instalacji i aktualizacji: tryb jasny/ciemny, styl, animacje (pełne, delikatne, wyłączone), charakter ruchu, tempo, kolor i wielkość tekstu — z podglądem na żywo. Uruchomisz go ponownie w „Wyglądzie”.
- Material You bierze kolory z tapety telefonu (Android 12+). Klasyczny wygląd Szepta zostaje bez zmian — w kreatorze wystarczy „Zostaw klasyczny”.

## 3.2
- Naprawiona awaria: Szept nie zamyka się już, gdy połączenie z przekaźnikiem zerwie się w trakcie wysyłania (np. przy przejściu z Wi-Fi na LTE).
- Stałe powiadomienie nie odświeża się już co chwilę i ma przycisk „Ukryj” — po wyłączeniu kanału „Działanie w tle” Szept dalej odbiera wiadomości i rozmowy od razu (Ustawienia → Połączenie i bateria).
- Tryb „Oszczędzanie baterii” działa bez stałego powiadomienia: nowe wiadomości co ok. 15 minut.
- Lokalizacja na żywo ma osobne powiadomienie — ukrycie „Działania w tle” go nie chowa.
- Gry w rozmowie: powiadomienie „Twój ruch”, gdy przeciwnik wykona ruch (szachy, warcaby, statki…), oraz gdy ktoś pobije Twój wynik w wyzwaniu.
- Gry: przesunięcie palcem od krawędzi ekranu nie zamyka już gry (najpierw pytanie „Zakończyć grę?”), a ekran nie gaśnie w trakcie gry.
- Po awarii Szept proponuje wysłanie dziennika błędów twórcy (bez treści wiadomości); dziennik zawiera też model telefonu.

## 3.1
- Ponad 75 nowych gier — razem prawie 80, w 8 kategoriach: zręcznościowe, logiczne, pamięć i refleks, słowa i quizy, karty i kości, planszowe, imprezowe i Python.
- Nowy wybór gry (spinacz → Gra): ikony w tym samym stylu co reszta menu, wyszukiwarka i filtry „W grupie”, „We dwoje”, „Wyzwania”, „Sam”.
- Gry dla jednej osoby: 2048, Wąż, Klocki, Arkanoid, Saper, Sudoku, Literaki, Generał, Oczko, Łap jajka i wiele innych — z menu ⋮ → Gry albo z rozmowy.
- Wyzwania w rozmowie: wyślij grę z wynikiem — każdy gra ten sam układ, a w dymku widać ranking.
- Gry we dwoje ruch po ruchu: szachy, warcaby, czwórki, reversi, pięć w rzędzie, statki, młynek, kalaha, kropki i kreski, zapałki, kamień-papier-nożyce — także z komputerem.
- Gry w grupie: wisielec, emoji-zagadki, pytanie na czas, kto pierwszy napisze, co wolisz, nigdy przenigdy, prawda czy wyzwanie, kto z nas…, ruletka, oczko, karty i więcej.
- Wynik i „Łącznie”: po każdej grze najpierw widać bieżący wynik, a przycisk „Łącznie” pokazuje tabelę wszystkich wyników, rekord, średnią i ranking osób w rozmowie.
- Gry w Pythonie (pygame) działają w telefonie: wbudowany „Wheelie Simulator 2D”, a administrator może rozsyłać kolejne gry (panel administratora → Gry).

## 3.0
- Wyślij, gdy będzie online: przytrzymaj przycisk wysyłania → „🟢 Wyślij, gdy będzie online” — wiadomość czeka i wychodzi sama, gdy rozmówca otworzy Szept.
- Tłumaczenie w telefonie: przytrzymaj wiadomość → „🌐 Przetłumacz”. Treść nie opuszcza telefonu — internet potrzebny tylko raz, do pobrania pakietu języka.
- Formatowanie tekstu: *pogrubienie*, _kursywa_, ~przekreślenie~, `kod` i ||spoiler|| (ukryty tekst — odkrywa się po dotknięciu, w powiadomieniach jest zakryty).
- Fałszywy PIN (Prywatność i blokada): drugi PIN otwiera „pusty” Szept bez Twoich rozmów i kontaktów. Prawdziwe wiadomości przychodzą dalej, ale bez powiadomień, dopóki nie wpiszesz prawdziwego PIN-u.
- Zamaskowana ikona: Szept może udawać działający „Kalkulator” — otwiera się dopiero po wpisaniu Twojego kodu i „=”.
- Automatyczne czyszczenie: w profilu osoby lub informacjach o grupie ustawisz, żeby wiadomości starsze niż 7, 30 albo 90 dni same znikały z tego telefonu.
- Podgląd Szeptu na liście ostatnich aplikacji jest zasłonięty (można wyłączyć w Prywatność i blokada → Zrzuty ekranu).
- Gry w czacie (📎 → 🎮 Gra): kółko i krzyżyk, rzut kośćmi i „Kto szybciej?” — grane wiadomościami, bez żadnego serwera.

## 2.9
- Rozmowy działają od razu także przez internet komórkowy — serwery pośredniczące (Metered i ExpressTURN) są wbudowane w aplikację (zaszyfrowane), nic nie trzeba ustawiać.
- Rozmowy: kilka serwerów TURN naraz (np. Metered i ExpressTURN), każdy z własnym użytkownikiem i hasłem — telefon używa tego, który działa.
- Adres serwera TURN można wkleić tak, jak pokazuje go dostawca (np. „free.expressturn.com:3478”) — Szept sam dopisze „turn:”.

## 2.8
- Rozmowy: naprawione wieczne „Łączenie…” — gdy połączenia nie da się zestawić, po 30 s pojawia się jasny komunikat (i wpis w czacie), zamiast wisieć bez końca.
- Rozmowy: panel administratora → „Wymuszanie” → „Serwer TURN dla wszystkich” — po rozesłaniu rozmowy działają także przez sieć komórkową, gdzie połączenie bezpośrednie jest blokowane.
- Rozmowy: pewniejsze wykrywanie nawiązania połączenia i więcej serwerów STUN.
- Dziennik błędów (Ustawienia → Pomoc) zapisuje przebieg łączenia rozmowy — łatwiej znaleźć przyczynę, gdy coś nie działa.

## 2.7
- Panel administratora → „Konta”: wyciszenie osoby (1 h – 30 dni albo na zawsze), blokada pisania (ban) i usunięcie konta — z powodem, który zobaczy ta osoba. Każdą sankcję można cofnąć.
- Panel administratora → „Dostęp”: podgląd hasła panelu (zapisanego zaszyfrowanie na tym telefonie) i kody jednorazowe — wejście do panelu bez hasła, działają tylko raz.
- Grupy: administrator grupy może wyciszyć osobę (1 h, 8 h, 1 dzień, 7 dni, do odwołania) albo ją zbanować — zbanowana nie wróci z linku zaproszenia. Lista zbanowanych z przyciskiem „Odbanuj”.
- Wyciszona osoba widzi w czacie, do kiedy nie może pisać.

## 2.6
- Naprawiona awaria aplikacji w tle (po zmianie zdjęcia profilowego lub banera aplikacja potrafiła się zamykać).
- Bezpieczeństwo: pliki od innych osób są dokładnie sprawdzane — złośliwa wiadomość nie może już usunąć danych ani wywrócić aplikacji.
- Błędny adres przekaźnika albo literówka w kodzie znajomego nie zamykają już aplikacji.
- Wysyłanie zdjęć, wideo, GIF-ów i albumów kończy się także po wyjściu z czatu (np. gdy ktoś zadzwoni).
- Nagrywanie głosówki i kamera notatki wideo wyłączają się po zamknięciu czatu/okna.
- Anulowanie „Zaplanuj” nie kasuje już wybranego zdjęcia; zdjęcie z aparatu nie ginie po obróceniu telefonu.
- Wiadomości w kolejce nie przepadają po 7 dniach bez internetu (czekają tak długo jak koperty — 21 dni).
- Dziennik błędów: Ustawienia → Pomoc → „Dziennik błędów” — można go skopiować i przesłać, gdy coś nie działa.

## 2.5
- GIF-y: przycisk „GIF” w polu wiadomości (albo spinacz → GIF). Każdy GIF widać animowany jeszcze przed wysłaniem.
- Moje GIF-y: własna kolekcja zapisana tylko w telefonie — dodasz GIF z telefonu albo zapiszesz GIF z rozmowy (dotknij go → „Zapisz w moich”). Przytrzymaj, aby usunąć.
- Wyszukiwarka GIF-ów KLIPY: popularne i wyszukiwanie po polsku. Wymaga bezpłatnego klucza z klipy.com (wpisz go w oknie GIF-ów albo administrator roześle go wszystkim).
- GIF wybrany z galerii zostaje animowany (wcześniej zamieniał się w zwykłe zdjęcie).
- Usunięto edytor zdjęć przy wysyłaniu i w relacjach — zostaje tylko kadrowanie zdjęcia profilowego i banera.

## 2.4
- Naprawione rozmowy prywatne — wcześniej dzwonek nie docierał do rozmówcy.
- Do trwającej rozmowy można dodawać osoby (ikona osoby z plusem) — dostają dzwonek; w grupie można też zadzwonić ponownie do tych, którzy nie odebrali.
- Nowy wygląd rozmów głosowych: duże zdjęcie rozmówcy, pulsowanie przy dzwonieniu, kolorowe tło. Rozmowa wideo we dwoje: obraz rozmówcy na cały ekran.
- Nie ma już okna „Nikt nie odebrał” — ekran rozmowy po prostu się zamyka, a w czacie zostaje wpis. Odrzucenie połączenia dzwoniący widzi od razu.
- Edytor zdjęć: przyciski nie chowają się pod paskami telefonu, wyraźny przycisk „Przytnij”, a ustawiony kadr zapisuje się też po „Gotowe” (wcześniej ginął — także przy zdjęciu profilowym i banerze).
- Na podglądzie zdjęcia przed wysłaniem jest przycisk „Edytuj / przytnij” (albo dotknij zdjęcia).
- Usuwanie ze znajomych: w profilu osoby „Usuń ze znajomych” (z opcją usunięcia rozmowy).
- Uwaga: rozmowy działają między telefonami z wersją 2.4 lub nowszą (w panelu administratora można wymusić aktualizację).

## 2.3
- Statusy znajomych: zielony — jest w aplikacji, żółty — aplikacja działa w tle, pomarańczowy — „zaraz wracam”, szary — nieaktywny (aplikacja wyłączona).
- Status widać jako kropkę przy awatarze na liście rozmów, pod nazwą w czacie i w profilu.
- Mój profil → „Mój status”: automatycznie albo „Zaraz wracam”; można też ukryć swój status przed innymi.
- Odpowiedź gestem: przesuń wiadomość w prawo, aby na nią odpowiedzieć; przytrzymaj, aby dodać reakcję.
- „Mój kod” ma teraz przycisk „Skanuj kod QR” — dodasz znajomego bez szukania innego ekranu.

## 2.2
- Prostsze ustawienia: kilka czytelnych kategorii zamiast długiej listy; szczegóły techniczne w „Połączenie i bateria”.
- PIN i kod awaryjny: ikonka kosza — usuwanie po wpisaniu PIN-u (wcześniej nie dało się ich wyłączyć).
- Wiadomość „usunięta u rozmówcy” ma u Ciebie oznaczenie (czerwona kropka, napis albo nic — Ustawienia → Wygląd).
- Zrzuty ekranu: informacja w czacie, gdy ktoś zrobi zrzut (na Androidzie 13 i starszym po włączeniu w Prywatności); opcja całkowitego zakazu zrzutów.
- Wiadomości i zdjęć czasowych nie da się utrwalić zrzutem ekranu.
- Lokalizacja: „tylko teraz” albo na żywo przez 15 min, 30 min, 1, 2 lub 8 godzin.
- W czacie u góry przycisk dzwonienia; wiadomości czasowe przeniesione do menu ⋮.
- Oficjalne konto „Szept” ✔ — wiadomości i aktualizacje, bez możliwości odpowiedzi.
- Znaczek weryfikacji ✔ przy nazwie, nadawany przez administratora (nie do podrobienia).
- Panel administratora (tylko z hasłem): aktualizacje i wiadomości do wybranych osób z licznikiem, znaczki, wymuszanie aktualizacji starych wersji.
- Naprawione: „Wyślij aktualizację” nic nie wysyłało (plik był za duży) — teraz plik idzie raz, do wybranych osób.
- Ekran „Co nowego” po każdej aktualizacji.
