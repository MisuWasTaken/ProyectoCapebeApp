package com.example.proyectocapebeapp.data.local

/**
 * Catálogo estático de las 16 regiones y 346 comunas de Chile.
 * Fuente de datos de referencia: https://gist.github.com/juanbrujo/0fd2f4d126b3ce5a95a7dd1f28b3d8dd
 * Solo se consulta en el dispositivo: no requiere red ni modifica la base de datos Room.
 */
object CatalogoChile {
    private val comunasPorRegion: Map<String, List<String>> = linkedMapOf(
        "Arica y Parinacota" to "Arica|Camarones|Putre|General Lagos".split("|").sorted(),
        "Tarapacá" to "Iquique|Alto Hospicio|Pozo Almonte|Camiña|Colchane|Huara|Pica".split("|").sorted(),
        "Antofagasta" to "Antofagasta|Mejillones|Sierra Gorda|Taltal|Calama|Ollagüe|San Pedro de Atacama|Tocopilla|María Elena".split("|").sorted(),
        "Atacama" to "Copiapó|Caldera|Tierra Amarilla|Chañaral|Diego de Almagro|Vallenar|Alto del Carmen|Freirina|Huasco".split("|").sorted(),
        "Coquimbo" to "La Serena|Coquimbo|Andacollo|La Higuera|Paiguano|Vicuña|Illapel|Canela|Los Vilos|Salamanca|Ovalle|Combarbalá|Monte Patria|Punitaqui|Río Hurtado".split("|").sorted(),
        "Valparaíso" to "Valparaíso|Casablanca|Concón|Juan Fernández|Puchuncaví|Quintero|Viña del Mar|Isla de Pascua|Los Andes|Calle Larga|Rinconada|San Esteban|La Ligua|Cabildo|Papudo|Petorca|Zapallar|Quillota|Calera|Hijuelas|La Cruz|Nogales|San Antonio|Algarrobo|Cartagena|El Quisco|El Tabo|Santo Domingo|San Felipe|Catemu|Llaillay|Panquehue|Putaendo|Santa María|Quilpué|Limache|Olmué|Villa Alemana".split("|").sorted(),
        "Libertador General Bernardo O’Higgins" to "Rancagua|Codegua|Coinco|Coltauco|Doñihue|Graneros|Las Cabras|Machalí|Malloa|Mostazal|Olivar|Peumo|Pichidegua|Quinta de Tilcoco|Rengo|Requínoa|San Vicente|Pichilemu|La Estrella|Litueche|Marchihue|Navidad|Paredones|San Fernando|Chépica|Chimbarongo|Lolol|Nancagua|Palmilla|Peralillo|Placilla|Pumanque|Santa Cruz".split("|").sorted(),
        "Maule" to "Talca|Constitución|Curepto|Empedrado|Maule|Pelarco|Pencahue|Río Claro|San Clemente|San Rafael|Cauquenes|Chanco|Pelluhue|Curicó|Hualañé|Licantén|Molina|Rauco|Romeral|Sagrada Familia|Teno|Vichuquén|Linares|Colbún|Longaví|Parral|Retiro|San Javier|Villa Alegre|Yerbas Buenas".split("|").sorted(),
        "Ñuble" to "Cobquecura|Coelemu|Ninhue|Portezuelo|Quirihue|Ránquil|Treguaco|Bulnes|Chillán Viejo|Chillán|El Carmen|Pemuco|Pinto|Quillón|San Ignacio|Yungay|Coihueco|Ñiquén|San Carlos|San Fabián|San Nicolás".split("|").sorted(),
        "Biobío" to "Concepción|Coronel|Chiguayante|Florida|Hualqui|Lota|Penco|San Pedro de la Paz|Santa Juana|Talcahuano|Tomé|Hualpén|Lebu|Arauco|Cañete|Contulmo|Curanilahue|Los Álamos|Tirúa|Los Ángeles|Antuco|Cabrero|Laja|Mulchén|Nacimiento|Negrete|Quilaco|Quilleco|San Rosendo|Santa Bárbara|Tucapel|Yumbel|Alto Biobío".split("|").sorted(),
        "La Araucanía" to "Temuco|Carahue|Cunco|Curarrehue|Freire|Galvarino|Gorbea|Lautaro|Loncoche|Melipeuco|Nueva Imperial|Padre Las Casas|Perquenco|Pitrufquén|Pucón|Saavedra|Teodoro Schmidt|Toltén|Vilcún|Villarrica|Cholchol|Angol|Collipulli|Curacautín|Ercilla|Lonquimay|Los Sauces|Lumaco|Purén|Renaico|Traiguén|Victoria".split("|").sorted(),
        "Los Ríos" to "Valdivia|Corral|Lanco|Los Lagos|Máfil|Mariquina|Paillaco|Panguipulli|La Unión|Futrono|Lago Ranco|Río Bueno".split("|").sorted(),
        "Los Lagos" to "Puerto Montt|Calbuco|Cochamó|Fresia|Frutillar|Los Muermos|Llanquihue|Maullín|Puerto Varas|Castro|Ancud|Chonchi|Curaco de Vélez|Dalcahue|Puqueldón|Queilén|Quellón|Quemchi|Quinchao|Osorno|Puerto Octay|Purranque|Puyehue|Río Negro|San Juan de la Costa|San Pablo|Chaitén|Futaleufú|Hualaihué|Palena".split("|").sorted(),
        "Aysén del General Carlos Ibáñez del Campo" to "Coyhaique|Lago Verde|Aysén|Cisnes|Guaitecas|Cochrane|O’Higgins|Tortel|Chile Chico|Río Ibáñez".split("|").sorted(),
        "Magallanes y de la Antártica Chilena" to "Punta Arenas|Laguna Blanca|Río Verde|San Gregorio|Cabo de Hornos|Antártica|Porvenir|Primavera|Timaukel|Natales|Torres del Paine".split("|").sorted(),
        "Metropolitana de Santiago" to "Cerrillos|Cerro Navia|Conchalí|El Bosque|Estación Central|Huechuraba|Independencia|La Cisterna|La Florida|La Granja|La Pintana|La Reina|Las Condes|Lo Barnechea|Lo Espejo|Lo Prado|Macul|Maipú|Ñuñoa|Pedro Aguirre Cerda|Peñalolén|Providencia|Pudahuel|Quilicura|Quinta Normal|Recoleta|Renca|Santiago|San Joaquín|San Miguel|San Ramón|Vitacura|Puente Alto|Pirque|San José de Maipo|Colina|Lampa|Tiltil|San Bernardo|Buin|Calera de Tango|Paine|Melipilla|Alhué|Curacaví|María Pinto|San Pedro|Talagante|El Monte|Isla de Maipo|Padre Hurtado|Peñaflor".split("|").sorted(),
    )

    val regiones: List<String> = comunasPorRegion.keys.toList()

    fun comunas(region: String): List<String> = comunasPorRegion[region].orEmpty()

    fun esSeleccionValida(region: String, comuna: String): Boolean =
        comuna in comunas(region)
}
