package com.nuestroviaje.app

/** The personal bits of the gift. Edit these freely. */
object Config {
    /** Friend's name or nickname, used in a few messages. */
    const val FRIEND_NAME = "amiga"

    /** "Play Our Song": any open.spotify.com link (track or playlist). */
    const val SPOTIFY_URL = "https://open.spotify.com/"

    /** One of these pops up at random from the ✨ Surprise button. */
    val SURPRISE_MESSAGES = listOf(
        "Gracias por subirte a este tren conmigo. 🚂",
        "Cada vagón es mejor porque estás tú.",
        "Próxima parada: más aventuras juntas.",
    )

    /** The hidden bunny (tap the little 🐰 at the bottom of the train). */
    const val BUNNY_NAMES = "los conejitos"
    const val BUNNY_MESSAGE = "Saludos especiales a $BUNNY_NAMES, los pasajeros más esponjosos del tren. 🐰"
}
