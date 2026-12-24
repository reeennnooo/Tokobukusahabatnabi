package id.sahabatnabi.tokobuku.data

object CatalogSeed {
    const val ADMIN_PIN = "admin123"
    const val FREE_SHIPPING_THRESHOLD = 150_000

    val COVER_PALETTES: List<CoverPalette> = listOf(
        CoverPalette("ocean", "#16324F", "#E6B86A", "#F7F3E9", "waves"),
        CoverPalette("terracotta", "#7C3626", "#F2C57C", "#FFF8F0", "columns"),
        CoverPalette("forest", "#1E4335", "#D8B46C", "#F4F1EA", "arch"),
        CoverPalette("slate", "#1F2937", "#60A5FA", "#F9FAFB", "orbits"),
        CoverPalette("ochre", "#8C621B", "#1F2421", "#FFFBF0", "coins"),
        CoverPalette("burgundy", "#5C1F2E", "#E8A89A", "#FDF5F5", "botanical"),
        CoverPalette("indigo", "#232B54", "#E9C46A", "#F4F5FA", "cosmos"),
        CoverPalette("teal", "#144D53", "#F4A261", "#F2F9F9", "bauhaus"),
        CoverPalette("charcoal", "#18181B", "#34D399", "#F4F4F5", "code"),
        CoverPalette("sand", "#4A3B32", "#E09F3E", "#FAF6F0", "strata"),
        CoverPalette("archipelago", "#2A403D", "#E9B872", "#F6F3EB", "map"),
        CoverPalette("crimson", "#432818", "#BB9457", "#FFE6A7", "ascent")
    )

    fun paletteById(id: String): CoverPalette =
        COVER_PALETTES.firstOrNull { it.id == id } ?: COVER_PALETTES.first()

    val CATEGORIES: List<String> = listOf(
        "Semua",
        "Sastra & Fiksi",
        "Pengembangan Diri",
        "Bisnis & Ekonomi",
        "Sains & Teknologi",
        "Sejarah & Budaya",
        "Desain & Seni"
    )

    val BOOK_CATEGORIES: List<String> = CATEGORIES.drop(1)

    val CONDITIONS: List<String> = listOf(
        "Baru Segel",
        "Preloved Mulus",
        "Langka / Kolektor"
    )

    val SELLER_TYPES: List<String> = listOf(
        "Perorangan",
        "Pustaka / Toko Buku"
    )

    val ORDER_STATUSES: List<String> = listOf(
        "Dikemas Penjual",
        "Dalam Pengiriman",
        "Selesai",
        "Dibatalkan"
    )

    val PAYMENT_METHODS: List<String> = listOf(
        "QRIS Instan",
        "Virtual Account",
        "GoPay / OVO",
        "COD Bayar di Tempat"
    )

    val PROMO_CODES: Map<String, PromoCode> = mapOf(
        "AKSARA10" to PromoCode("AKSARA10", isPercent = true, value = 10, label = "Diskon 10% Promo Aksara"),
        "ONGKIRFREE" to PromoCode("ONGKIRFREE", isPercent = false, value = 100, label = "Gratis Ongkir Penuh")
    )

    val ISBN_PRESETS: List<IsbnPreset> = listOf(
        IsbnPreset(
            isbn = "9786020332956",
            title = "Pulang",
            author = "Tere Liye",
            category = "Sastra & Fiksi",
            pages = 400,
            retailPrice = 99_000,
            synopsis = "Kisah Bujang menelusuri perjalanan pulang menembus dunia bayangan, persahabatan, dan makna keberanian sejati.",
            paletteId = "crimson"
        ),
        IsbnPreset(
            isbn = "9786024246945",
            title = "Laskar Pelangi",
            author = "Andrea Hirata",
            category = "Sastra & Fiksi",
            pages = 529,
            retailPrice = 109_000,
            synopsis = "Perjuangan sepuluh anak Belitung mempertahankan sekolah kecil mereka dengan mimpi besar dan persahabatan hangat.",
            paletteId = "ochre"
        ),
        IsbnPreset(
            isbn = "9780143127741",
            title = "Deep Work",
            author = "Cal Newport",
            category = "Pengembangan Diri",
            pages = 304,
            retailPrice = 145_000,
            synopsis = "Aturan praktis untuk membangun fokus mendalam tanpa distraksi di era kerja digital yang serba bising.",
            paletteId = "slate"
        )
    )

    val DEFAULT_USERS: List<SellerUser> = listOf(
        SellerUser(
            id = "usr-demo-1",
            name = "Pustaka Sahabat Nabi",
            sellerType = "Pustaka / Toko Buku",
            email = "pustaka@sahabatnabi.id",
            phone = "0812-3456-7890",
            city = "Jakarta Selatan",
            password = "123456",
            joinedAt = "12 Des 2026"
        )
    )

    val INITIAL_WISHLIST: List<String> = listOf("bk-1", "bk-12")

    val INITIAL_BOOKS: List<Book> = listOf(
        Book(
            id = "bk-1",
            title = "Laut Bercerita",
            author = "Leila S. Chudori",
            category = "Sastra & Fiksi",
            condition = "Preloved Mulus",
            price = 68_000,
            retailPrice = 115_000,
            rating = 4.9,
            reviewsCount = 142,
            pages = 379,
            year = 2017,
            publisher = "Kepustakaan Populer Gramedia",
            isbn = "9786024246945",
            language = "Indonesia",
            city = "Jakarta Selatan",
            seller = "Pustaka Kemang",
            sellerRating = 4.9,
            negotiable = true,
            minOffer = 60_000,
            stock = 2,
            paletteId = "ocean",
            moods = listOf("sastra"),
            conditionNotes = listOf(
                "Sampul mulus 95%, tanpa lipatan punggung",
                "Halaman bersih tanpa coretan",
                "Original KPG cetakan ke-45"
            ),
            synopsis = "Novel fiksi sejarah yang menuturkan kisah Biru Laut dan kawan-kawan aktivis mahasiswa di akhir dekade 1990-an, serta penantian panjang keluarga yang kehilangan.",
            excerpt = "Mataku menatap langit-langit yang lembap. Di luar sana, ombak Laut Jawa terdengar seperti napas panjang yang tak pernah selesai. Aku selalu percaya bahwa setiap cerita yang hilang akan selalu menemukan jalan pulang—meski harus menunggu bertahun-tahun dalam diam, tersimpan di sela-sela huruf yang kita tuliskan diam-diam.",
            reviews = listOf(
                BookReview("Nadia R.", 5, "Buku preloved tapi mulus banget kayak baru! Packing kardus + bubble wrap rapi.", "2 hari lalu"),
                BookReview("Dimas K.", 5, "Pengiriman cepat, penjual ramah saat saya tawar tipis.", "1 minggu lalu")
            )
        ),
        Book(
            id = "bk-2",
            title = "Filosofi Teras",
            author = "Henry Manampiring",
            category = "Pengembangan Diri",
            condition = "Baru Segel",
            price = 98_000,
            retailPrice = 118_000,
            rating = 4.8,
            reviewsCount = 218,
            pages = 320,
            year = 2023,
            publisher = "Penerbit Buku Kompas",
            isbn = "9786024125189",
            language = "Indonesia",
            city = "Bandung",
            seller = "Toko Buku Cikapundung",
            sellerRating = 5.0,
            negotiable = false,
            stock = 8,
            paletteId = "terracotta",
            moods = listOf("growth"),
            conditionNotes = listOf(
                "Baru bersegel plastik penerbit",
                "Edisi revisi terbaru dengan ilustrasi",
                "Bonus pembatas buku Aksara"
            ),
            synopsis = "Pengantar praktis filsafat Stoisisme kuno untuk mengatasi kecemasan, emosi negatif, dan membangun ketangguhan mental di tengah hiruk-pikuk kehidupan modern.",
            excerpt = "Ada hal-hal yang berada di bawah kendali kita, dan ada hal-hal yang tidak berada di bawah kendali kita. Sumber terbesar dari kegelisahan manusia modern bukanlah peristiwa itu sendiri, melainkan obsesi kita untuk memaksa hal-hal di luar kendali agar tunduk pada keinginan kita.",
            reviews = listOf(
                BookReview("Raka P.", 5, "Segel utuh, cetakan terbaru dan original 100%.", "3 hari lalu")
            )
        ),
        Book(
            id = "bk-3",
            title = "Bumi Manusia",
            author = "Pramoedya Ananta Toer",
            category = "Sastra & Fiksi",
            condition = "Langka / Kolektor",
            price = 145_000,
            retailPrice = 165_000,
            rating = 5.0,
            reviewsCount = 189,
            pages = 535,
            year = 2015,
            publisher = "Lentera Dipantara",
            isbn = "9789799731234",
            language = "Indonesia",
            city = "Yogyakarta",
            seller = "Kios Lawas Malioboro",
            sellerRating = 4.9,
            negotiable = true,
            minOffer = 130_000,
            stock = 1,
            paletteId = "forest",
            moods = listOf("sastra", "wawasan"),
            conditionNotes = listOf(
                "Edisi sampul klasik Lentera Dipantara (Hard-to-find)",
                "Kertas sedikit menguning alami khas koleksi",
                "Jilid benang kuat, bebas sobek"
            ),
            synopsis = "Roman pembuka Tetralogi Buru yang mengisahkan Minke, pemuda pribumi terpelajar di masa Hindia Belanda, berhadapan dengan ketidakadilan kolonial dan cinta kepada Annelies.",
            excerpt = "Seorang terpelajar harus sudah berbuat adil sejak dalam pikiran apalagi dalam perbuatan. Di atas kertas-kertas berbahasa Belanda yang kugoreskan tiap malam, aku mulai menyadari bahwa dunia modern datang membawa dua wajah: cahaya pengetahuan sekaligus bayang-bayang penindasan.",
            reviews = listOf(
                BookReview("Sinta W.", 5, "Cetakan lama yang dicari-cari! Kondisi terawat luar biasa.", "5 hari lalu")
            )
        ),
        Book(
            id = "bk-4",
            title = "Atomic Habits",
            author = "James Clear",
            category = "Pengembangan Diri",
            condition = "Baru Segel",
            price = 108_000,
            retailPrice = 135_000,
            rating = 4.9,
            reviewsCount = 312,
            pages = 356,
            year = 2024,
            publisher = "Gramedia Pustaka Utama",
            isbn = "9786020633176",
            language = "Indonesia",
            city = "Jakarta Pusat",
            seller = "Aksara Official Store",
            sellerRating = 5.0,
            negotiable = false,
            stock = 14,
            paletteId = "slate",
            moods = listOf("growth", "bisnis"),
            conditionNotes = listOf(
                "100% Original GPU bersegel",
                "Kertas bookpaper ringan nyaman dibaca",
                "Garansi tukar jika cacat cetak"
            ),
            synopsis = "Panduan berbasis riset tentang bagaimana perubahan kecil 1% setiap hari menghasilkan transformasi kebiasaan luar biasa melalui empat hukum perubahan perilaku.",
            excerpt = "Kebiasaan adalah bunga majemuk dari perbaikan diri. Jika Anda bisa menjadi 1 persen lebih baik setiap hari selama satu tahun, Anda akan berakhir tiga puluh tujuh kali lebih baik saat selesai. Anda tidak naik ke level tujuan Anda; Anda jatuh ke level sistem Anda.",
            reviews = listOf(
                BookReview("Budi H.", 5, "Wajib punya. Pengiriman same-day sampai sore.", "1 hari lalu")
            )
        ),
        Book(
            id = "bk-5",
            title = "The Psychology of Money",
            author = "Morgan Housel",
            category = "Bisnis & Ekonomi",
            condition = "Preloved Mulus",
            price = 62_000,
            retailPrice = 98_000,
            rating = 4.8,
            reviewsCount = 164,
            pages = 262,
            year = 2022,
            publisher = "Baca",
            isbn = "9786026486578",
            language = "Indonesia",
            city = "Surabaya",
            seller = "Rak Baca Tunjungan",
            sellerRating = 4.8,
            negotiable = true,
            minOffer = 54_000,
            stock = 1,
            paletteId = "ochre",
            moods = listOf("bisnis", "growth"),
            conditionNotes = listOf(
                "Preloved koleksi pribadi, dibaca 1 kali",
                "Ada pembatas pita bersih",
                "Bebas stabilo dan lipatan"
            ),
            synopsis = "Sembilan belas kisah pendek yang mengeksplorasi cara manusia berpikir tentang uang, keserakahan, kebahagiaan, dan mengapa perilaku jauh lebih penting daripada rumus finansial.",
            excerpt = "Keberhasilan finansial bukanlah ilmu eksakta. Ini adalah keterampilan lunak, di mana cara Anda berperilaku lebih penting daripada seberapa cerdas Anda. Kekayaan sejati adalah apa yang tidak Anda lihat—mobil yang tidak dibeli, kebebasan memilih bangun pagi untuk melakukan hal yang bermakna.",
            reviews = listOf(
                BookReview("Fajar A.", 5, "Hemat hampir 40% dan bukunya masih wangi baru.", "4 hari lalu")
            )
        ),
        Book(
            id = "bk-6",
            title = "Sapiens: Riwayat Singkat Umat Manusia",
            author = "Yuval Noah Harari",
            category = "Sejarah & Budaya",
            condition = "Preloved Mulus",
            price = 89_000,
            retailPrice = 155_000,
            rating = 4.9,
            reviewsCount = 197,
            pages = 525,
            year = 2021,
            publisher = "Kepustakaan Populer Gramedia",
            isbn = "9786024244163",
            language = "Indonesia",
            city = "Bandung",
            seller = "Lapak Dago Atas",
            sellerRating = 4.9,
            negotiable = true,
            minOffer = 78_000,
            stock = 1,
            paletteId = "sand",
            moods = listOf("wawasan"),
            conditionNotes = listOf(
                "Sudah tersampul mika bening rapi",
                "Punggung buku mulus tanpa retak",
                "Original KPG"
            ),
            synopsis = "Perjalanan ambisius menelusuri sejarah Homo sapiens dari Revolusi Kognitif 70.000 tahun silam hingga revolusi pertanian, uang, imperium, dan era sains modern.",
            excerpt = "Seratus ribu tahun yang lalu, setidaknya enam spesies manusia menghuni bumi. Hari ini hanya tinggal satu: kita, Homo sapiens. Rahasia keberhasilan kita bukanlah otot yang lebih kuat, melainkan kemampuan unik untuk bekerja sama secara fleksibel dalam jumlah besar berkat fiksi bersama.",
            reviews = listOf(
                BookReview("Laras M.", 5, "Sudah disampul mika, bersih banget!", "6 hari lalu")
            )
        ),
        Book(
            id = "bk-7",
            title = "Cantik Itu Luka",
            author = "Eka Kurniawan",
            category = "Sastra & Fiksi",
            condition = "Baru Segel",
            price = 118_000,
            retailPrice = 138_000,
            rating = 4.8,
            reviewsCount = 131,
            pages = 486,
            year = 2023,
            publisher = "Gramedia Pustaka Utama",
            isbn = "9786020366517",
            language = "Indonesia",
            city = "Semarang",
            seller = "Aksara Official Store",
            sellerRating = 5.0,
            negotiable = false,
            stock = 6,
            paletteId = "burgundy",
            moods = listOf("sastra"),
            conditionNotes = listOf(
                "Baru bersegel edisi terbaru",
                "Diterjemahkan ke lebih dari 30 bahasa"
            ),
            synopsis = "Epik realisme magis yang memadukan sejarah kolonial, mitos keluarga Dewi Ayu, dan satire tajam mengenai Indonesia melalui narasi yang tak terlupakan.",
            excerpt = "Suatu sore di akhir pekan di bulan Maret, Dewi Ayu bangkit dari kuburan setelah dua puluh satu tahun kematian. Angin laut berembus pelan menyapu tanah pekuburan yang sunyi, seolah seluruh kota pesisir telah lama menunggu sebuah rahasia besar dibuka kembali.",
            reviews = listOf(
                BookReview("Hendra S.", 5, "Karya sastra Indonesia kelas dunia.", "1 minggu lalu")
            )
        ),
        Book(
            id = "bk-8",
            title = "Clean Code",
            author = "Robert C. Martin",
            category = "Sains & Teknologi",
            condition = "Preloved Mulus",
            price = 175_000,
            retailPrice = 320_000,
            rating = 4.9,
            reviewsCount = 84,
            pages = 464,
            year = 2020,
            publisher = "Pearson / Prentice Hall",
            isbn = "9780132350884",
            language = "Inggris",
            city = "Depok",
            seller = "Kode & Kertas",
            sellerRating = 4.9,
            negotiable = true,
            minOffer = 155_000,
            stock = 1,
            paletteId = "charcoal",
            moods = listOf("bisnis", "wawasan"),
            conditionNotes = listOf(
                "Edisi impor asli berbahasa Inggris",
                "Kondisi 92% mulus, ada beberapa lipatan sudut tipis",
                "Halaman cetak sangat tajam"
            ),
            synopsis = "Panduan klasik rekayasa perangkat lunak tentang cara menulis kode yang rapi, mudah dibaca, modular, dan tahan uji untuk tim developer profesional.",
            excerpt = "Code is clean if it can be understood easily—by everyone on the team. Clean code can be read and enhanced by a developer other than its original author. Ratio of time spent reading versus writing is well over 10 to 1, so making it easy to read makes it easier to write.",
            reviews = listOf(
                BookReview("Arif T.", 5, "Susah cari yang ori murah, ini worth it banget!", "3 hari lalu")
            )
        ),
        Book(
            id = "bk-9",
            title = "The Design of Everyday Things",
            author = "Don Norman",
            category = "Desain & Seni",
            condition = "Baru Segel",
            price = 139_000,
            retailPrice = 175_000,
            rating = 4.9,
            reviewsCount = 96,
            pages = 368,
            year = 2023,
            publisher = "Basic Books / Edisi Revisi",
            isbn = "9780465050659",
            language = "Inggris",
            city = "Jakarta Selatan",
            seller = "Studio Baca Selatan",
            sellerRating = 5.0,
            negotiable = false,
            stock = 5,
            paletteId = "teal",
            moods = listOf("bisnis", "wawasan"),
            conditionNotes = listOf(
                "Edisi revisi & diperluas, baru segel",
                "Wajib baca untuk UI/UX dan Product Designer"
            ),
            synopsis = "Buku fundamental tentang desain berpusat pada manusia: mengapa sebuah pintu membuat kita bingung harus mendorong atau menarik, dan prinsip affordance serta signifier.",
            excerpt = "Two of the most important characteristics of good design are discoverability and understanding. When we interact with a product, we need to figure out how to work it—if a simple door requires a sign saying \"Push\", the design has already failed its user.",
            reviews = listOf(
                BookReview("Clara V.", 5, "Pengiriman super aman, sudut buku tidak penyok sama sekali.", "2 hari lalu")
            )
        ),
        Book(
            id = "bk-10",
            title = "Nusantara: Sejarah Indonesia",
            author = "Bernard H.M. Vlekke",
            category = "Sejarah & Budaya",
            condition = "Langka / Kolektor",
            price = 168_000,
            retailPrice = 210_000,
            rating = 4.9,
            reviewsCount = 58,
            pages = 508,
            year = 2016,
            publisher = "Kepustakaan Populer Gramedia",
            isbn = "9789799101075",
            language = "Indonesia",
            city = "Yogyakarta",
            seller = "Kios Lawas Malioboro",
            sellerRating = 4.9,
            negotiable = true,
            minOffer = 150_000,
            stock = 1,
            paletteId = "archipelago",
            moods = listOf("wawasan"),
            conditionNotes = listOf(
                "Edisi hardcover koleksi terbatas",
                "Peta historis lipat di dalam masih utuh lengkap",
                "Kondisi terawat 93%"
            ),
            synopsis = "Karya historiografi monumental yang merangkum dinamika kepulauan Nusantara mulai dari kerajaan maritim Sriwijaya dan Majapahit hingga terbentuknya Indonesia modern.",
            excerpt = "Kepulauan yang membentang di sepanjang khatulistiwa ini bukanlah sekadar kumpulan pulau yang terpisah oleh lautan; justru lautlah yang selama berabad-abad menjadi jalan raya perniagaan, pertukaran bahasa, dan simpul peradaban maritim Asia Tenggara.",
            reviews = listOf(
                BookReview("Wahyu N.", 5, "Hardcover mulus, peta lipatnya masih utuh!", "1 minggu lalu")
            )
        ),
        Book(
            id = "bk-11",
            title = "Zero to One",
            author = "Peter Thiel & Blake Masters",
            category = "Bisnis & Ekonomi",
            condition = "Preloved Mulus",
            price = 54_000,
            retailPrice = 98_000,
            rating = 4.7,
            reviewsCount = 112,
            pages = 224,
            year = 2022,
            publisher = "Gramedia Pustaka Utama",
            isbn = "9786020319872",
            language = "Indonesia",
            city = "Tangerang",
            seller = "Rak Founder BSD",
            sellerRating = 4.8,
            negotiable = true,
            minOffer = 46_000,
            stock = 2,
            paletteId = "crimson",
            moods = listOf("bisnis"),
            conditionNotes = listOf(
                "Ringkas, mudah ditamatkan dalam akhir pekan",
                "Kondisi 94% mulus tanpa coretan"
            ),
            synopsis = "Catatan tajam tentang membangun startup dan masa depan: mengapa inovasi sejati melompat dari nol ke satu (mencipta hal baru), bukan sekadar menyalin dari satu ke n.",
            excerpt = "Setiap momen dalam bisnis hanya terjadi sekali. Bill Gates berikutnya tidak akan membangun sistem operasi. Larry Page berikutnya tidak akan membuat mesin pencari. Jika Anda menyalin mereka, Anda tidak sedang belajar dari mereka.",
            reviews = listOf(
                BookReview("Kevin L.", 5, "Harga mantap, buku ringan tapi isinya padat.", "5 hari lalu")
            )
        ),
        Book(
            id = "bk-12",
            title = "Kosmos",
            author = "Carl Sagan",
            category = "Sains & Teknologi",
            condition = "Baru Segel",
            price = 124_000,
            retailPrice = 158_000,
            rating = 5.0,
            reviewsCount = 153,
            pages = 432,
            year = 2023,
            publisher = "Kepustakaan Populer Gramedia",
            isbn = "9786024242244",
            language = "Indonesia",
            city = "Malang",
            seller = "Pustaka Ijen",
            sellerRating = 4.9,
            negotiable = false,
            stock = 4,
            paletteId = "indigo",
            moods = listOf("wawasan", "sastra"),
            conditionNotes = listOf(
                "Baru bersegel, halaman ilustrasi penuh warna",
                "Terjemahan resmi KPG"
            ),
            synopsis = "Eksplorasi puitis mengenai asal-usul alam semesta, bintang, evolusi kehidupan, dan tempat manusia yang rapuh namun menakjubkan di tengah samudra kosmik.",
            excerpt = "Kosmos adalah segala sesuatu yang pernah ada, sedang ada, atau akan pernah ada. Nitrogen dalam DNA kita, kalsium dalam gigi kita, besi dalam darah kita—semuanya ditempa di bagian dalam bintang-bintang yang runtuh. Kita terbuat dari debu bintang.",
            reviews = listOf(
                BookReview("Anisa D.", 5, "Bahasa terjemahannya puitis sekali dan ilustrasi berwarna.", "2 hari lalu")
            )
        )
    )
}
