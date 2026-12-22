package com.nuestroviaje.app

/** The personal bits of the gift. Edit these freely. */
object Config {
    /** Friend's name or nickname, used in a few messages. */
    const val FRIEND_NAME = "Abi"

    /**
     * Music button. "Playlist aleatoria" plays the songs in app/src/main/assets/music/
     * inside the app. "Abrir en Brave" opens this link in Brave (no ads); if Brave is
     * missing, the app offers to install it.
     */
    const val SONG_URL = "https://www.youtube.com/watch?v=axxDdYlVegg&list=RDGMEMCMFH2exzjBeE_zAHHJOdxgVMaxxDdYlVegg&start_radio=1"
    const val PREFERRED_BROWSER = "com.brave.browser"

    /** One of these pops up at random from the ✨ Surprise button. */
    val SURPRISE_MESSAGES = listOf(
        // De gratitud y cariño
        "Gracias por hacer que hasta los días más pesados se sientan ligeros.",
        "Si el mundo fuera más como tú, todo sería muchísimo más bonito.",
        "Qué suerte tan grande la mía de coincidir contigo en esta vida.",
        "Tu amistad es de mis lugares favoritos para estar.",
        "Nunca subestimes el bien que le haces a la gente que te quiere.",
        // Recordatorios suaves para su día
        "Solo pasaba a recordarte que eres suficiente, tal y como eres hoy.",
        "Respira hondo: lo estás haciendo mucho mejor de lo que crees.",
        "Ojalá hoy te pase algo bonito, aunque sea un detalle pequeñito.",
        "Tómate un respiro, date crédito por lo lejos que has llegado.",
        "Mereces el mismo cariño y paciencia que siempre le das a los demás.",
        // Para días difíciles
        "No tienes que poder con todo hoy; si te cansas, aquí estoy.",
        "Hasta los días grises pasan, y tú nunca tienes que atravesarlos sola.",
        "Aunque no nos veamos seguido, mi apoyo sigue exactamente en el mismo lugar.",
        "Si hoy te faltan ganas, te mando un poquito de las mías.",
        // Cortos y cómplices
        "Si te sientes perdida, avísame y nos perdemos juntas pero con algo rico de comer.",
        "Te quiero incluso más de lo que quiero no contestar mensajes.",
        "Eres mi notificación favorita, incluso cuando no escribes.",
        "Gracias por existir y por ser exactamente tú.",
    )

    /** The hidden bunny (tap the little 🐰 at the bottom of the train). */
    const val BUNNY_NAMES = "Ener y Blanco"
    const val BUNNY_MESSAGE = "Saludos especiales a $BUNNY_NAMES, los pasajeros más esponjosos del tren. 🐰"
}
