# Sistema de Soporte Técnico, Proyecto final ADA I

Aplicación de escritorio en Java Swing para registrar y atender solicitudes de soporte técnico. El motor guarda las solicitudes en un árbol rojinegro, que sirve para buscar y listar por id, y en una cola, que define el orden de atención (FIFO). Las dos estructuras las implementó el equipo.

## Requisitos y dependencias

Se necesita el JDK 17 o superior. Se probó con OpenJDK 17.0.19. La interfaz usa un record, que pide Java 16 o más.

No usa librerías externas: ni Maven, ni Gradle, ni archivos jar de terceros. Todo viene con el JDK.

El motor usa java.time para la fecha de registro. Sus estructuras usan solo arreglos y nodos propios.

La interfaz usa javax.swing y java.awt para las ventanas y el dibujo, y java.util.List solo para pasar los datos a las pantallas, como herramienta auxiliar.

La fuente Oxanium es opcional, tiene licencia OFL y viene en la carpeta fonts. Si no se encuentra, la interfaz usa Segoe UI y funciona igual.

## Compilar y ejecutar

Todos los comandos se ejecutan desde la carpeta del proyecto.

Con el script, en Windows:

powershell -File ejecutar.ps1

A mano, en PowerShell:

javac -encoding UTF-8 -d out (Get-ChildItem src -Recurse -Filter *.java).FullName

java -cp out ui.Main

A mano, en Linux, macOS o Git Bash:

javac -encoding UTF-8 -d out $(find src -name "*.java")

java -cp out ui.Main

Para arrancar sin datos de ejemplo se agrega --vacio al final del script o del comando java.

En IntelliJ basta con abrir la carpeta y ejecutar ui.Main.

## Ingreso de datos (formato de entrada)

Los datos se ingresan desde la interfaz gráfica. El programa no lee ningún archivo.

En la pantalla Nueva solicitud el usuario llena tres campos y presiona Crear ticket.

Solicitante: texto libre, nombre o código. Es obligatorio y no puede quedar en blanco.

Tipo: Falla de equipos, Conectividad, Plataformas o Software. Se elige con botones, así que siempre es válido.

Descripción: texto libre. Es obligatoria y no puede quedar en blanco.

El id, la fecha y hora, y el estado inicial los asigna el motor. Toda solicitud nueva empieza como pendiente: queda al final de la cola, esperando a que la atiendan. El id es consecutivo (SOL-001, SOL-002, y así), y la pantalla muestra cuál será el próximo antes de registrar. Como nadie escribe ids, no se pueden crear duplicados desde la interfaz. Aun así, el árbol los rechaza si llegan, en ArbolRojinegro.insertar.

En la pantalla Buscar el id se puede escribir como número (7) o con el prefijo (SOL-007). Se toman solo los dígitos.

Al arrancar, ui/DatosEjemplo.java registra 10 solicitudes de ejemplo con las mismas llamadas que usa la interfaz: registrar, atenderSiguiente, resolver y cancelar. Por eso pasan por el motor, el árbol y la cola. Quedan 7 pendientes, 1 en atención, 1 resuelta y 1 cancelada. Con --vacio no se cargan.

## Arquitectura

La arquitectura es por capas, y cada capa solo conoce la de abajo. De arriba hacia abajo:

Las pantallas (ui/Vista) solo conocen ServicioSoporte.

ServicioSoporte es la interfaz, el contrato: registrar, consultar, atender, resolver, cancelar, listar y resumen.

AdaptadorGestor implementa ServicioSoporte. Pasa los arreglos del motor a List y los contadores a Resumen.

GestorSoporte es el motor: tiene la lógica y las validaciones.

ArbolRojinegro y ColaSolicitudes son las estructuras que usa el motor.

Patrón Adapter: AdaptadorGestor hace que el GestorSoporte del equipo cumpla ServicioSoporte sin cambiar su lógica.

Inyección de dependencias por constructor: ui.Main arma todo una sola vez, con new AdaptadorGestor(new GestorSoporte()), y ese servicio se le pasa a cada pantalla. Las pantallas nunca crean el motor ni saben que existe GestorSoporte.

Patrón Facade: GestorSoporte esconde el árbol y la cola detrás de operaciones simples, como atenderSiguiente o consultarPorId.

Las pantallas no se suscriben a cambios. Después de cada acción vuelven a pedir los datos al servicio con Pantalla.mostrar().

## De dónde sale cada dato

Registrar: inserta en el árbol y encola.

Consultar por id: búsqueda en el árbol.

Atender siguiente: desencola y salta las canceladas que sigan en la cola.

Resolver y cancelar: búsqueda en el árbol y cambio de estado.

Todas, por id ascendente o descendente: recorrido inorden del árbol, sin sort.

Pendientes: recorrido de la cola, en orden de atención.

En atención, resueltas y canceladas: recorrido inorden del árbol filtrado por estado.

Resumen: contadores del GestorSoporte.

El motor devuelve arreglos (Solicitud[]) y no usa colecciones de Java. El adaptador los pasa a List solo para Swing.

## Manejo de errores

El motor detecta el error y lanza SoporteExcepcion, de la carpeta excepciones, con un mensaje claro. El adaptador lo deja pasar con throws, sin try. La pantalla lo atrapa y lo muestra en el aviso rojo. La interfaz no decide las reglas: solo oculta los botones que no aplican y muestra el mensaje del motor.

Solicitante o descripción vacíos: lo detecta GestorSoporte.registrarSolicitud. Mensaje: "El solicitante y la descripción son obligatorios."

Id duplicado: lo detecta ArbolRojinegro.insertar. Mensaje: "Ya existe una solicitud con ID: X".

Id inexistente: lo detecta GestorSoporte.consultarPorId. Mensaje: "No existe ninguna solicitud con ID: X".

Atender sin pendientes: lo detecta GestorSoporte.atenderSiguiente. Mensaje: "No hay solicitudes pendientes por atender".

Cambiar una solicitud cerrada (resuelta o cancelada): lo detecta Solicitud.cambiarEstado. Mensaje: "La solicitud #X ya está cerrada".

Resolver una pendiente sin atenderla: lo detecta Solicitud.cambiarEstado. Mensaje: "Una solicitud pendiente pasa primero a EN_ATENCION".

Devolver a pendiente una solicitud en atención: lo detecta Solicitud.cambiarEstado. Mensaje: "Una solicitud en atención no puede volver a estado PENDIENTE."

Dónde se atrapan los errores:

VistaNueva.crear muestra el mensaje y además marca en rojo los campos vacíos.

VistaBuscar.buscar avisa "Escribe un id para buscar." si no se escribe ningún número, y muestra "No existe ninguna solicitud con id X." si el id no existe.

VistaAtencion.accion usa un solo try/catch para Atender, Resolver y Cancelar.

ui.Main imprime en la terminal si fallan los datos de ejemplo, y abre la ventana igual.

## Reglas de la pantalla Atención

Atender siempre toma la primera pendiente (FIFO). Solo la primera pendiente muestra ese botón.

Se puede cancelar cualquier solicitud que no esté resuelta, sea pendiente o en atención.

En cada columna, la primera solicitud se ve completa y las demás como tiras apiladas. Al pasar el mouse por una tira, se despliega hacia arriba con sus botones.

## Estructura de carpetas

src/estructuras: árbol rojinegro, cola y sus nodos, del equipo.

src/logica: GestorSoporte (motor), ServicioSoporte (contrato), AdaptadorGestor y Resumen.

src/modelo: Solicitud, EstadoSolicitud y TipoRequerimiento.

src/excepciones: SoporteExcepcion.

src/ui: pantallas y componentes dibujados a mano. La ventana mínima es de 1100 por 720.

fonts: fuente Oxanium.
