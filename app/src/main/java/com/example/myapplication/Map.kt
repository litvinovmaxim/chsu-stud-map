package ru.chsu.studentmap

/**
 * Категории объектов на карте.
 * Вкладка "Избранное" показывает только сохранённые пользователем объекты.
 */
enum class PlaceCategory(val title: String) {
    ALL("Все"),
    BUILDINGS("Корпуса"),
    DORMITORIES("Общежития"),
    FOOD("Быстрое питание"),
    FAVORITES("Избранное")
}

data class MapPoint(
    val id: String,
    val title: String,
    val category: PlaceCategory,
    val latitude: Double,
    val longitude: Double,
    // Адрес здания (если знаем)
    val address: String? = null,
    // Флаг, что это корпус или общежитие ЧГУ, а не случайная точка
    val isCampus: Boolean = false
)

val sampleMapPoints = listOf(
    MapPoint("1", "Главный корпус № 5", PlaceCategory.BUILDINGS, 59.123946, 37.921325, address = "пр-кт Луначарского, 5", isCampus = true),
    MapPoint("2", "Учебный корпус № 1", PlaceCategory.BUILDINGS, 59.120521, 37.931145, address = "Советский пр-кт, 8", isCampus = true),
    MapPoint("3", "Учебный корпус № 6", PlaceCategory.BUILDINGS, 59.120720, 37.929562, address = "Советский пр-кт, 10", isCampus = true),
    MapPoint("4", "Учебный корпус № 3", PlaceCategory.BUILDINGS, 59.124575, 37.920116, address = "ул. Максима Горького, 14", isCampus = true),
    MapPoint("5", "Учебный корпус № 4", PlaceCategory.BUILDINGS, 59.123500, 37.927700, address = "ул. Дзержинского, 30", isCampus = true),
    MapPoint("6", "Учебный корпус № 2", PlaceCategory.BUILDINGS, 59.133371, 37.902455, address = "пр-кт Победы, 12", isCampus = true),
    MapPoint("7", "Учебный корпус № 7", PlaceCategory.BUILDINGS, 59.124800, 37.919300, address = "ул. Максима Горького, 12", isCampus = true),
    MapPoint("8", "Учебный корпус № 8", PlaceCategory.BUILDINGS, 59.1224319, 37.9288976, address = "Советский пр-кт, 25", isCampus = true),
    MapPoint("9", "Спортивный комплекс \"Университетский\"", PlaceCategory.BUILDINGS, 59.117777, 37.917664, address = "ул. Труда, 3", isCampus = true),
    MapPoint("10", "ФОК на Чкалова", PlaceCategory.BUILDINGS, 59.129913, 37.874562, address = "ул. Чкалова, 31А", isCampus = true),
    MapPoint("11", "Студенческое общежитие № 1", PlaceCategory.DORMITORIES, 59.138160, 37.926328, address = "ул. Максима Горького, 42", isCampus = true),
    MapPoint("12", "Студенческое общежитие № 2", PlaceCategory.DORMITORIES, 59.134568, 37.892156, address = "ул. Мира, 7", isCampus = true),
    MapPoint("13", "Столовая № 5", PlaceCategory.FOOD, 59.124598, 37.931048, address = "Советский проспект, 30Б", isCampus = true)
)
