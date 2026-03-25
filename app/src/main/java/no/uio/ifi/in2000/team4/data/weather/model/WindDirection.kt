package no.uio.ifi.in2000.team4.data.weather.model
enum class WindDirection {
    N, NE, E, SE, S, SW, W, NW;

    companion object {
        fun fromDegrees(degrees: Double): WindDirection {
            val normalized = ((degrees % 360) + 360) % 360
            val directions = entries
            val index = ((normalized + 22.5) / 45.0).toInt() % directions.size
            return directions[index]
        }
    }
}