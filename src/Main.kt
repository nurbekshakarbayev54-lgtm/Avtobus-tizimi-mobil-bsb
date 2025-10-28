import kotlin.random.Random
import java.time.LocalTime
import java.time.format.DateTimeFormatter


data class Haydovchi(
    val haydovchilikGuvohnomaId: Int,
    var ism: String,
    var familiya: String,
    val pasportId: String,
    var telefonRaqam: String,
    var avtobus: Avtobus? = null
)


data class Avtobus(
    val id: Int,
    val yonalish: Yonalish
)


data class Yonalish(
    val id: Int,
    val nomi: String,
    val bekatlar: MutableList<Bekat> = mutableListOf()
)


data class Bekat(
    val nomi: String,
    val oldingiBekatdanMasofa: Int
)


data class IshKuni(
    val haydovchi: Haydovchi,
    val avtobus: Avtobus,
    val yonalish: Yonalish,
    var tashrifBuyurilganBekatlar: MutableList<Bekat>,
    val jamiMasofa: Int,
    var kunlikIshHaqqi: Int = 0,
    var aylanishlar: Int = 0,
    var malumot: MutableList<String> = mutableListOf()
)


class AvtobusBoshqaruvTizimi {
    private val avtobuslar = mutableListOf<Avtobus>()
    private val yonalishlar = mutableListOf<Yonalish>()


    private val bekatNomiRuyxati = listOf(
        "Amir Temur xiyoboni",
        "Buyuk Ipak Yoli metrosi",
        "Paxtakor stadion",
        "Chilonzor bekati",
        "Minor masjidi",
        "Alisher Navoiy bogi",
        "Toshkent vokzali",
        "Yunusobod bozori",
        "Diplomatiya va Xalqaro Iqtisodiyot instituti",
        "Mustaqillik maydoni",
        "TTZ bekati",
        "Yangiobod markazi",
        "Qoyliq bozori",
        "Beruniy metrosi",
        "Bodomzor"
    )


    private val yonalishNomiRuyxati = listOf(
        "Toshkent — Chilonzor yonalishi",
        "Yunusobod — Qoyliq yonalishi",
        "Beruniy — Paxtakor yonalishi",
        "Bodomzor — Minor yonalishi",
        "Mustaqillik — Buyuk Ipak Yoli yonalishi"
    )


    fun tasodifiyBekatlarYaratish(): List<Bekat> {
        val soni = Random.nextInt(8, 12)
        val tanlanganNomlar = bekatNomiRuyxati.shuffled().take(soni)
        val bekatlar = mutableListOf<Bekat>()

        var jamiMasofa = 0
        for (nom in tanlanganNomlar) {
            val masofa = Random.nextInt(3, 10)
            jamiMasofa += masofa
            bekatlar.add(Bekat(nom, jamiMasofa))
        }
        return bekatlar
    }


    fun tasodifiyYonalishYaratish(): Yonalish {
        val nomi = yonalishNomiRuyxati.random()
        val bekatlar = tasodifiyBekatlarYaratish()
        val id = Random.nextInt(1, 1000)
        val yonalish = Yonalish(id, nomi, bekatlar.toMutableList())
        yonalishlar.add(yonalish)
        return yonalish
    }


    fun tasodifiyAvtobusYaratish(yonalish: Yonalish): Avtobus {
        val id = Random.nextInt(1, 1000)
        val avtobus = Avtobus(id, yonalish)
        avtobuslar.add(avtobus)
        return avtobus
    }


    fun avtobusniHaydovchigaBiriktirish(haydovchi: Haydovchi, avtobus: Avtobus) {
        haydovchi.avtobus = avtobus
    }


    fun jamiMasofaniHisoblash(yonalish: Yonalish): Int {
        return yonalish.bekatlar.lastOrNull()?.oldingiBekatdanMasofa ?: 0
    }


    fun yonalishniBajarishniSimulyatsiyaQilish(haydovchi: Haydovchi): Triple<MutableList<Bekat>, Int, MutableList<String>> {
        val yonalish = haydovchi.avtobus!!.yonalish
        val jamiMasofa = jamiMasofaniHisoblash(yonalish)


        val aylanishlarSoni = Random.nextInt(3, 9)
        val tashrifBekatlar = mutableListOf<Bekat>()
        val malumot = mutableListOf<String>()


        var vaqt = LocalTime.of(6, 30)
        val formatter = DateTimeFormatter.ofPattern("HH:mm") // vaqt uchun ChatGPT ishlatdim


        for (i in 1..aylanishlarSoni) {
            val bekatJuftliklari = yonalish.bekatlar.zipWithNext()
            for ((dan, ga) in bekatJuftliklari) {
                val masofa = ga.oldingiBekatdanMasofa - dan.oldingiBekatdanMasofa
                val tezlik = Random.nextInt(40, 80)
                val daqiqa = (masofa.toDouble() / tezlik * 60).toInt().coerceAtLeast(1)
                val keyingiVaqt = vaqt.plusMinutes(daqiqa.toLong())
                malumot.add("[${vaqt.format(formatter)}] ${dan.nomi} → ${ga.nomi} | ${masofa} km | ${tezlik} km/soat")
                vaqt = keyingiVaqt
            }


            val teskariJuftliklar = yonalish.bekatlar.reversed().zipWithNext()
            for ((dan, ga) in teskariJuftliklar) {
                val masofa = dan.oldingiBekatdanMasofa - ga.oldingiBekatdanMasofa
                val tezlik = Random.nextInt(40, 80)
                val daqiqa = (masofa.toDouble() / tezlik * 60).toInt().coerceAtLeast(1)
                val keyingiVaqt = vaqt.plusMinutes(daqiqa.toLong())
                malumot.add("[${vaqt.format(formatter)}] ${dan.nomi} → ${ga.nomi} | ${masofa} km | ${tezlik} km/soat")
                vaqt = keyingiVaqt
            }


            tashrifBekatlar.addAll(yonalish.bekatlar)
            tashrifBekatlar.addAll(yonalish.bekatlar.reversed())
        }


        return Triple(tashrifBekatlar, aylanishlarSoni, malumot)
    }


    fun ishKuniniHisoblash(haydovchi: Haydovchi): IshKuni {
        val yonalish = haydovchi.avtobus!!.yonalish
        val (tashrifBekatlar, aylanishlarSoni, malumot) = yonalishniBajarishniSimulyatsiyaQilish(haydovchi)
        val jamiMasofa = jamiMasofaniHisoblash(yonalish) * aylanishlarSoni * 2


        val ishKuni = IshKuni(haydovchi,haydovchi.avtobus!!,yonalish, tashrifBekatlar, jamiMasofa, 0, aylanishlarSoni, malumot)


        ishKuni.kunlikIshHaqqi = if (aylanishlarSoni < 3) 50000  else 100000 * aylanishlarSoni
        return ishKuni
    }


    fun ishKuniHisobotiniChiqarish(ishKuni: IshKuni) {
        println("Haydovchi: ${ishKuni.haydovchi.ism} ${ishKuni.haydovchi.familiya}")
        println("Haydovchilik ID: ${ishKuni.haydovchi.haydovchilikGuvohnomaId}")
        println("Pasport ID: ${ishKuni.haydovchi.pasportId}")
        println("Avtobus ID: ${ishKuni.avtobus.id}")
        println("Yonalish: ${ishKuni.yonalish.nomi}")
        println("Aylanishlar soni: ${ishKuni.aylanishlar}")
        println("Jami masofa: ${ishKuni.jamiMasofa} km")
        println("Kunlik ish haqi: ${ishKuni.kunlikIshHaqqi} som")
        println("---------- Harakat malumoti ----------")
        ishKuni.malumot.forEach { println(it) }
        println("----------------------------------\n")
    }
    fun haydovchiHolatiniChiqarish(haydovchi: Haydovchi) {
        val avtobus = haydovchi.avtobus ?: return println("Haydovchi avtobusga biriktirilmagan.")
        val bekatlar = avtobus.yonalish.bekatlar
        val joriyIndex = Random.nextInt(1, bekatlar.size - 1)
        val joriyBekat = bekatlar[joriyIndex]
        val oldingiBekat = bekatlar[joriyIndex - 1]
        val keyingiBekat = bekatlar[joriyIndex + 1]
        val masofaOrqaga = joriyBekat.oldingiBekatdanMasofa - oldingiBekat.oldingiBekatdanMasofa
        val masofaOldinga = keyingiBekat.oldingiBekatdanMasofa - joriyBekat.oldingiBekatdanMasofa
        val tezlik = Random.nextInt(40, 80)
        val vaqtOldinga = (masofaOldinga.toDouble() / tezlik * 60).toInt()


        println("Haydovchi ismi: ${haydovchi.ism} ${haydovchi.familiya}")
        println("Avtobus ID: ${avtobus.id}")
        println("Hozirgi bekat: ${joriyBekat.nomi}")
        println("Oldingi bekat: ${oldingiBekat.nomi} (${masofaOrqaga} km orqada)")
        println("Keyingi bekat: ${keyingiBekat.nomi} | Masofa: ${masofaOldinga} km | Taxminan: ${vaqtOldinga} daqiqa | Tezlik: ${tezlik} km/soat")
        println("-----------------------------------\n")
    }
}
fun main() {
    val tizim = AvtobusBoshqaruvTizimi()


    val haydovchilar = listOf(
        Haydovchi(1001, "Qodir", "Tolipov", "P123456", "+998901234567"),
        Haydovchi(1002, "Aziz", "Usmonov", "P654321", "+998909876543"),
        Haydovchi(1003, "Jamshid", "Sodiqov", "P987654", "+998903456789"),
        Haydovchi(1004, "Oybek", "Abdullayev", "P112233", "+998907654321"),
        Haydovchi(1005, "Sarvar", "Xalilov", "P445566", "+998935678901")
    )
    val avtobuslar = haydovchilar.map {
        val yonalish = tizim.tasodifiyYonalishYaratish()
        tizim.tasodifiyAvtobusYaratish(yonalish)
    }


    haydovchilar.forEachIndexed { index, haydovchi ->
        tizim.avtobusniHaydovchigaBiriktirish(haydovchi, avtobuslar[index])
    }


    println("=== KUNLIK HISOBOT ===\n")
    haydovchilar.forEach { haydovchi ->
        val ishKuni = tizim.ishKuniniHisoblash(haydovchi)
        tizim.ishKuniHisobotiniChiqarish(ishKuni)
    }
    println("=== HAYDOVCHILAR HOLATI ===\n")
    haydovchilar.forEach { haydovchi ->
        tizim.haydovchiHolatiniChiqarish(haydovchi)
    }
}

