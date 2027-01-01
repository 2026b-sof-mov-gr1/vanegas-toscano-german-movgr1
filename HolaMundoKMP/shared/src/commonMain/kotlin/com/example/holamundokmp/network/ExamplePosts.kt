package com.example.holamundokmp.network

/**
 * JSONPlaceholder solo devuelve texto de relleno en latín ("sunt aut facere..."). Para que la pantalla
 * se entienda, el formulario se rellena con una de estas publicaciones ficticias según el ID consultado.
 */
private val examples = listOf(
    "Bache peligroso frente a la escuela" to
        "Desde la lluvia del martes se abrió un hueco en el carril derecho. Los carros frenan de golpe y los niños cruzan justo ahí. Pusimos un cono, pero hace falta bachear pronto.",
    "Minga de limpieza este sábado en el parque" to
        "Nos reunimos a las 08:00 junto a las canchas. Lleven guantes y fundas; el comité pone las palas y el refrigerio. Mientras más vecinos vengamos, más rápido terminamos.",
    "Tres noches sin luz en la esquina de la panadería" to
        "El poste está apagado desde el domingo y la parada de bus queda a oscuras. Ya ingresé el reporte con foto. Si también les afecta, comenten para darle prioridad.",
    "Corte de agua programado para el jueves" to
        "El servicio se suspenderá de 09:00 a 15:00 por el cambio de una válvula. Recomiendan almacenar agua la noche anterior. Avisen a los adultos mayores de su edificio.",
    "Se perdió Luna, perrita mestiza color miel" to
        "Salió por el portón ayer a las seis de la tarde. Lleva collar rojo y es muy tranquila. Si la ven, por favor no la persigan y dejen un comentario con el lugar.",
    "Ya repararon la fuga de la calle principal" to
        "Después de cinco días, hoy cambiaron la tubería y el agua dejó de correr por la acera. Falta reponer los adoquines. Gracias a quienes insistieron con los reportes.",
    "Nuevo horario del camión recolector" to
        "Desde esta semana pasa lunes, miércoles y viernes a partir de las 19:00. Saquen la basura solo esos días para que los perros no rompan las fundas.",
    "Feria de productores en la casa comunal" to
        "El domingo habrá frutas, queso y pan de casa desde las 07:30. Son productores pequeños y los precios son buenos. Lleven bolsas de tela y monedas sueltas.",
    "Semáforo dañado en la avenida" to
        "Está en amarillo intermitente desde la mañana y nadie cede el paso. Hay mucha congestión entre las 17:00 y las 19:00. Si pueden, tomen la calle paralela.",
    "Clases gratuitas de fútbol para niños" to
        "Empiezan el lunes a las 16:00 en la cancha del barrio, para edades de 7 a 12 años. Solo necesitan zapatos deportivos, agua y la autorización de un representante.",
    "Árbol caído bloquea la acera" to
        "El viento de anoche tumbó una rama grande junto al centro de salud. No hay heridos, pero las sillas de ruedas no pueden pasar. Ya se pidió el retiro.",
    "Reunión vecinal sobre seguridad" to
        "Será el miércoles a las 19:30 en la casa comunal. Revisaremos la alarma comunitaria, las luminarias pendientes y el grupo de contacto. Asista al menos una persona por casa."
)

/** Misma publicación (ID y usuario del servidor) con un título y un contenido legibles. */
fun Post.withExampleText(): Post {
    val (title, body) = examples[(id - 1).mod(examples.size)]
    return copy(title = title, body = body)
}
