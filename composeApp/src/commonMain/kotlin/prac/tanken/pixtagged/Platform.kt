package prac.tanken.pixtagged

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform