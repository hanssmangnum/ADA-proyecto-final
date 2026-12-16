package ui;

import excepciones.SoporteExcepcion;
import logica.ServicioSoporte;
import modelo.TipoRequerimiento;

/** Datos de prueba: se cargan al arrancar ui.Main (salvo con --vacio)  usando solo las operaciones normales del servicio. */
public final class DatosEjemplo {
    private DatosEjemplo() { }

    public static void cargar(ServicioSoporte s) throws SoporteExcepcion {
        s.registrar("Camila R.", TipoRequerimiento.CONECTIVIDAD, "Sin internet en la sala de profesores.");
        s.registrar("Andrés M.", TipoRequerimiento.FALLA_EQUIPO, "El computador del laboratorio 3 no enciende.");
        s.registrar("Laura P.", TipoRequerimiento.PLATAFORMAS, "No puedo entrar al aula virtual desde ayer y me pide cambiar la contraseña.");
        s.registrar("Julián G.", TipoRequerimiento.SOFTWARE, "Instalar el editor de código en el aula 5.");
        s.registrar("Mario T.", TipoRequerimiento.CONECTIVIDAD, "El wifi de la biblioteca se corta cada hora.");
        s.registrar("Ana L.", TipoRequerimiento.SOFTWARE, "Licencia del antivirus vencida en secretaría.");
        s.registrar("Diego O.", TipoRequerimiento.FALLA_EQUIPO, "Proyector del salón 204 sin imagen.");
        s.registrar("Sofía C.", TipoRequerimiento.FALLA_EQUIPO, "El teclado del puesto 12 no responde.");
        s.registrar("Pablo R.", TipoRequerimiento.CONECTIVIDAD, "Caída de red en el bloque B.");
        s.registrar("Iván S.", TipoRequerimiento.PLATAFORMAS, "El correo institucional rechaza mi clave.");
        // Estados variados: 1 y 2 pasan a atención; 1 se resuelve; 4 se cancela.
        s.atenderSiguiente();
        s.atenderSiguiente();
        s.resolver(1);
        s.cancelar(4);
    }
}
