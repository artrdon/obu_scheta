package ru.denis.accounttrainer

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import kotlin.random.Random

private data class Account(val code: String, val name: String, val subs: List<Pair<String, String>> = emptyList())
private data class Card(val code: String, val name: String)

class MainActivity : Activity() {
    private val bg = Color.rgb(245, 246, 248)
    private val ink = Color.rgb(25, 30, 40)
    private val muted = Color.rgb(111, 119, 132)
    private val blue = Color.rgb(36, 87, 214)
    private val green = Color.rgb(25, 130, 85)
    private var includeSubs = false
    private var direction = 0 // 0: name -> code, 1: code -> name
    private var cards: List<Card> = emptyList()
    private var deck: MutableList<Card> = mutableListOf()
    private var current: Card? = null
    private var revealed = false
    private var total = 0
    private var root: LinearLayout? = null
    private var question: TextView? = null
    private var answer: TextView? = null
    private var counter: TextView? = null
    private var action: Button? = null

    private val accounts = listOf(
        Account("01", "Основные средства"),
        Account("02", "Амортизация основных средств"),
        Account("03", "Доходные вложения в материальные ценности"),
        Account("04", "Нематериальные активы"),
        Account("05", "Амортизация нематериальных активов"),
        Account("07", "Оборудование к установке"),
        Account("08", "Вложения во внеоборотные активы", listOf(
            "1" to "Приобретение земельных участков", "2" to "Приобретение объектов природопользования",
            "3" to "Строительство объектов основных средств", "4" to "Приобретение объектов основных средств",
            "5" to "Приобретение нематериальных активов", "6" to "Перевод молодняка животных в основное стадо",
            "7" to "Приобретение взрослых животных", "8" to "Выполнение НИОКР и технологических работ")),
        Account("09", "Отложенные налоговые активы"),
        Account("10", "Материалы", listOf(
            "1" to "Сырье и материалы", "2" to "Покупные полуфабрикаты и комплектующие изделия, конструкции и детали",
            "3" to "Топливо", "4" to "Тара и тарные материалы", "5" to "Запасные части", "6" to "Прочие материалы",
            "7" to "Материалы, переданные в переработку на сторону", "8" to "Строительные материалы",
            "9" to "Инвентарь и хозяйственные принадлежности", "10" to "Специальная оснастка и специальная одежда на складе",
            "11" to "Специальная оснастка и специальная одежда в эксплуатации")),
        Account("11", "Животные на выращивании и откорме"),
        Account("14", "Резервы под снижение стоимости материальных ценностей"),
        Account("15", "Заготовление и приобретение материальных ценностей"),
        Account("16", "Отклонение в стоимости материальных ценностей"),
        Account("19", "Налог на добавленную стоимость по приобретенным ценностям", listOf(
            "1" to "НДС при приобретении основных средств", "2" to "НДС по приобретенным нематериальным активам",
            "3" to "НДС по приобретенным материально-производственным запасам")),
        Account("20", "Основное производство"), Account("21", "Полуфабрикаты собственного производства"),
        Account("23", "Вспомогательные производства"), Account("25", "Общепроизводственные расходы"),
        Account("26", "Общехозяйственные расходы"), Account("28", "Брак в производстве"),
        Account("29", "Обслуживание производства и хозяйства"), Account("40", "Выпуск продукции (работ, услуг)"),
        Account("41", "Товары", listOf("1" to "Товары на складах", "2" to "Товары в розничной торговле", "3" to "Тара под товаром и порожняя", "4" to "Покупные изделия")),
        Account("42", "Торговая наценка"), Account("43", "Готовая продукция"), Account("44", "Расходы на продажу"),
        Account("45", "Товары отгруженные"), Account("46", "Выполненные этапы по незавершенным работам"),
        Account("50", "Касса", listOf("1" to "Касса организации", "2" to "Операционная касса", "3" to "Денежные документы")),
        Account("51", "Расчетные счета"), Account("52", "Валютные счета"),
        Account("55", "Специальные счета в банках", listOf("1" to "Аккредитивы", "2" to "Чековые книжки", "3" to "Депозитные счета")),
        Account("57", "Переводы в пути"), Account("58", "Финансовые вложения", listOf("1" to "Паи и акции", "2" to "Долговые ценные бумаги", "3" to "Предоставленные займы", "4" to "Вклады по договору простого товарищества")),
        Account("59", "Резервы под обесценение финансовых вложений"),
        Account("60", "Расчеты с поставщиками и подрядчиками"), Account("62", "Расчеты с покупателями и заказчиками"),
        Account("63", "Резервы по сомнительным долгам"), Account("66", "Расчеты по краткосрочным кредитам и займам"),
        Account("67", "Расчеты по долгосрочным кредитам и займам"), Account("68", "Расчеты по налогам и сборам"),
        Account("69", "Расчеты по социальному страхованию и обеспечению", listOf("1" to "Расчеты по социальному страхованию", "2" to "Расчеты по пенсионному обеспечению", "3" to "Расчеты по обязательному медицинскому страхованию")),
        Account("70", "Расчеты с персоналом по оплате труда"), Account("71", "Расчеты с подотчетными лицами"),
        Account("73", "Расчеты с персоналом по прочим операциям", listOf("1" to "Расчеты по предоставленным займам", "2" to "Расчеты по возмещению материального ущерба")),
        Account("75", "Расчеты с учредителями", listOf("1" to "Расчеты по вкладам в уставный капитал", "2" to "Расчеты по выплате доходов")),
        Account("76", "Расчеты с разными дебиторами и кредиторами", listOf("1" to "Расчеты по имущественному и личному страхованию", "2" to "Расчеты по претензиям", "3" to "Расчеты по причитающимся дивидендам и другим доходам", "4" to "Расчеты по депонированным суммам")),
        Account("77", "Отложенные налоговые обязательства"), Account("79", "Внутрихозяйственные расчеты", listOf("1" to "Расчеты по выделенному имуществу", "2" to "Расчеты по текущим операциям", "3" to "Расчеты по договору доверительного управления имуществом")),
        Account("80", "Уставный капитал"), Account("81", "Собственные акции (доли)"), Account("82", "Резервный капитал"),
        Account("83", "Добавочный капитал"), Account("84", "Нераспределенная прибыль (непокрытый убыток)"), Account("86", "Целевое финансирование"),
        Account("90", "Продажи", listOf("1" to "Выручка", "2" to "Себестоимость продаж", "3" to "Налог на добавленную стоимость", "4" to "Акцизы", "9" to "Прибыль или убыток от продаж")),
        Account("91", "Прочие доходы и расходы", listOf("1" to "Прочие доходы", "2" to "Прочие расходы", "9" to "Сальдо прочих доходов и расходов")),
        Account("94", "Недостачи и потери от порчи ценностей"), Account("96", "Резервы предстоящих расходов"),
        Account("97", "Расходы будущих периодов"), Account("98", "Доходы будущих периодов", listOf(
            "1" to "Доходы, полученные в счет будущих периодов", "2" to "Безвозмездные поступления",
            "3" to "Предстоящие поступления задолженности по недостачам прошлых лет", "4" to "Разница между суммой взыскания и балансовой стоимостью недостач")),
        Account("99", "Прибыли и убытки"),
        Account("001", "Арендованные основные средства"),
        Account("002", "Товарно-материальные ценности, принятые на ответственное хранение"),
        Account("003", "Материалы, принятые в переработку"),
        Account("004", "Товары, принятые на комиссию"),
        Account("005", "Оборудование, принятое для монтажа"),
        Account("006", "Бланки строгой отчетности"),
        Account("007", "Списанная в убыток задолженность неплатежеспособных дебиторов"),
        Account("008", "Обеспечения обязательств и платежей полученные"),
        Account("009", "Обеспечения обязательств и платежей выданные"),
        Account("010", "Износ основных средств"),
        Account("011", "Основные средства, сданные в аренду")
    )

    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); showHome() }

    private fun base(): LinearLayout {
        val outer = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(bg); setPadding(dp(22), dp(18), dp(22), dp(18)) }
        root = outer
        return outer
    }
    private fun text(value: String, size: Float, color: Int = ink, bold: Boolean = false): TextView = TextView(this).apply {
        text = value; textSize = size; setTextColor(color); gravity = Gravity.CENTER
        if (bold) setTypeface(typeface, Typeface.BOLD)
        setPadding(dp(4), dp(6), dp(4), dp(6))
    }
    private fun button(label: String, primary: Boolean = true, onClick: () -> Unit): Button = Button(this).apply {
        text = label; isAllCaps = false; textSize = 16f; setTextColor(if (primary) Color.WHITE else ink)
        background = rounded(if (primary) blue else Color.WHITE, 14)
        setPadding(dp(12), dp(8), dp(12), dp(8)); setOnClickListener { onClick() }
    }
    private fun rounded(color: Int, radius: Int): GradientDrawable = GradientDrawable().apply { setColor(color); cornerRadius = dp(radius).toFloat() }
    private fun add(parent: LinearLayout, view: View, height: Int = -2, top: Int = 10) { parent.addView(view, LinearLayout.LayoutParams(-1, if (height == -2) -2 else dp(height)).apply { topMargin = dp(top) }) }
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun header(parent: LinearLayout, subtitle: String) {
        add(parent, text("ТРЕНАЖЁР СЧЕТОВ", 13f, blue, true), top = 6)
        add(parent, text(subtitle, 25f, ink, true), top = 8)
    }
    private fun showHome() {
        val l = base(); header(l, "Бухгалтерский учёт")
        add(l, text("Запоминай номера и названия счетов в удобном темпе.", 15f, muted), top = 8)
        add(l, text("1. Выбери режим", 18f, ink, true), top = 30)
        add(l, button("Без субсчетов", true) { includeSubs = false; showDirection() }, top = 14)
        add(l, button("С субсчетами", false) { includeSubs = true; showDirection() }, top = 10)
        add(l, text("В режиме с субсчетами родительский счёт и его субсчета идут отдельными вопросами. Например: 10 и 10/1.", 13f, muted), top = 12)
        add(l, text("Работает полностью офлайн", 13f, muted), top = 28)
        setContentView(l)
    }
    private fun showDirection() {
        val l = base(); header(l, "Направление теста")
        add(l, text(if (includeSubs) "Режим: с субсчетами" else "Режим: без субсчетов", 14f, muted), top = 12)
        add(l, text("2. Что будем угадывать?", 18f, ink, true), top = 30)
        add(l, button("По наименованию счёта", true) { start(0) }, top = 14)
        add(l, button("По номеру счёта", false) { start(1) }, top = 10)
        add(l, button("Назад", false) { showHome() }, top = 26)
        setContentView(l)
    }
    private fun start(dir: Int) {
        direction = dir
        val list = mutableListOf<Card>()
        accounts.forEach { a ->
            list.add(Card(a.code, a.name))
            if (includeSubs) a.subs.forEach { s -> list.add(Card("${a.code}/${s.first}", s.second)) }
        }
        cards = list
        deck.clear(); deck.addAll(cards.shuffled())
        total = 0; revealed = false
        nextCard(); showQuiz()
    }
    private fun nextCard() {
        if (deck.isEmpty()) deck.addAll(cards.filter { it != current }.shuffled())
        current = deck.removeAt(0); revealed = false
    }
    private fun showQuiz() {
        val l = base(); header(l, "Тренировка")
        val mode = if (includeSubs) "С субсчетами" else "Без субсчетов"
        val way = if (direction == 0) "Название → номер" else "Номер → название"
        add(l, text("$mode  ·  $way", 13f, muted), top = 8)
        counter = text("Вопросов: $total", 14f, muted)
        add(l, counter!!, top = 18)
        val card = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER; background = rounded(Color.WHITE, 22); setPadding(dp(18), dp(30), dp(18), dp(30)) }
        question = text("", 25f, ink, true).apply { minHeight = dp(130) }
        card.addView(question, LinearLayout.LayoutParams(-1, -2))
        answer = text("", 18f, green, true)
        card.addView(answer, LinearLayout.LayoutParams(-1, -2))
        add(l, card, top = 24)
        action = button("Проверить", true) { reveal() }
        add(l, action!!, top = 22)
        add(l, button("Завершить тренировку", false) { showDirection() }, top = 10)
        updateCard()
        setContentView(l)
    }
    private fun updateCard() {
        val c = current ?: return
        question?.text = if (direction == 0) c.name else c.code
        answer?.text = ""
        answer?.visibility = View.GONE
        action?.text = "Проверить"
        counter?.text = "Вопросов: $total"
    }
    private fun reveal() {
        if (revealed) {
            nextCard(); showQuiz(); return
        }
        val c = current ?: return
        total++
        answer?.text = if (direction == 0) c.code else c.name
        answer?.visibility = View.VISIBLE
        action?.text = "Далее"
        revealed = true
        counter?.text = "Вопросов: $total"
    }
}
