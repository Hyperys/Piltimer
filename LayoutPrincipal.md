1. Global Navigation Bar (Capa Superior)
Componente: global-nav.  

Altura: 44px.  

Color de fondo #f9f9f9 .  

Tipografía: nav-link (google fonts, Negro).  

Distribución (Horizontal):

Izquierda: Icono de Piltimer (Logo).

Centro: Enlaces de navegación: "Inicio", "Mis Medicamentos", "Historial", "Configuración".

Derecha: Icono de Perfil / Usuario.

1.5. Separacion Line: #727272

2. Sub-Navigation Bar (Capa de Contexto)
Componente: sub-nav-frosted.  

Altura: 52px.  

Color de fondo: #f9f9f9 (Canvas Parchment) con 80% de opacidad y efecto de desenfoque (blur).  

Borde inferior: 1px sólido #e0e0e0 (Hairline).  

Distribución (Horizontal):

Izquierda: Título de la sección actual (ej. "Recordatorios de Hoy") en tagline.  

Derecha: Botón de acción primaria button-primary con el texto "+ Añadir Medicamento".  

Estilo del botón: Color #0066cc (Action Blue), forma de píldora (rounded.pill), texto blanco.  

3. Área de Contenido Principal (The Museum Gallery)
Color de fondo base: #ffffff (Pure White) o #f5f5f7 (Parchment) para alternar secciones.  

Estructura de "Tiles" (Tarjetas):

Utiliza product-tile-light para mostrar la medicación próxima.  

Headline: Nombre del medicamento en display-lg (40px, Peso 600) con espaciado apretado (-0.374px).  

Tagline: Dosis y hora (ej. "1 tableta - 09:00 AM") en lead (28px, Peso 400).  

Imagen: Render del medicamento (fotografía limpia) con la única sombra permitida en el sistema: rgba(0, 0, 0, 0.22) 3px 5px 30px.  

Acciones: Dos botones estilo píldora: "Confirmar Toma" (Azul) y "Posponer" (Ghost pill con borde azul).  

4. Footer (Área Legal y Soporte)
Componente: footer.  

Color de fondo: #f5f5f7 (Parchment).  

Texto: Color #727272.  

Contenido: Enlaces densos con interlineado relajado (2.41) para facilitar la lectura a adultos mayores.  

Consideraciones para Piltimer (Adultos 50+)
Escalado de Texto: No bajes de los 17px para el cuerpo de texto (body).  

Interacción: Cada vez que el usuario presione un botón, aplica un transform: scale(0.95) para dar feedback visual de la pulsación.  

Espaciado: Mantén al menos 80px de padding vertical entre los bloques de medicamentos para evitar que la interfaz se sienta saturada o confusa.