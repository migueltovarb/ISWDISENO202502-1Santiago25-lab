package control_asistencia_estudiantes;

import java.util.Scanner;

public class ControlAsistenciaEstudiantes {

    
    public static final int DIAS_SEMANA = 5;
    public static final int NUM_ESTUDIANTES = 4;

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        
        char[][] asistencia = new char[NUM_ESTUDIANTES][DIAS_SEMANA];
        String[] estudiantes = new String[NUM_ESTUDIANTES];
        boolean datosRegistrados = false;

        
        System.out.println("Ingrese los nombres de los " + NUM_ESTUDIANTES + " estudiantes:");
        for (int i = 0; i < NUM_ESTUDIANTES; i++) {
            System.out.print("Estudiante " + (i + 1) + ": ");
            estudiantes[i] = sc.nextLine();
            
        }

        int opcion = 0;

     
        while (opcion != 4) {
            System.out.println("\n===== MENÚ =====");
            System.out.println("1. Ver asistencia individual");
            System.out.println("2. Ver resumen general");
            System.out.println("3. Volver a registrar asistencia");
            System.out.println("4. Salir");
            System.out.print("Seleccione una opción: ");
            opcion = sc.nextInt();

        
            switch (opcion) {
                case 1:
                    if (!datosRegistrados) {
                        System.out.println("Debe registrar asistencia primero.");
                        registrarAsistencia(sc, asistencia, estudiantes);
                        datosRegistrados = true;
                    }
                    verAsistenciaIndividual(sc, asistencia, estudiantes);
                    break;

                case 2:
                    if (!datosRegistrados) {
                        System.out.println("Debe registrar asistencia primero.");
                        registrarAsistencia(sc, asistencia, estudiantes);
                        datosRegistrados = true;
                    }
                    verResumenGeneral(asistencia, estudiantes);
                    break;

                case 3:
                    registrarAsistencia(sc, asistencia, estudiantes);
                    datosRegistrados = true;
                    break;

                case 4:
                    System.out.println("Saliendo del sistema...");
                    break;

                default:
                    System.out.println("Opción inválida.");
            }
        }

        sc.close();
    }

    
    public static void registrarAsistencia(Scanner sc, char[][] asistencia, String[] estudiantes) {
        System.out.println("\n=== Registrar asistencia (P=Presente, A=Ausente) ===");
        for (int i = 0; i < NUM_ESTUDIANTES; i++) {
            System.out.println("Estudiante: " + estudiantes[i]);
            for (int j = 0; j < DIAS_SEMANA; j++) {
                char valor;
                do {
                    System.out.print(" Día " + (j + 1) + ": ");
                    valor = sc.next().toUpperCase().charAt(0);
                    if (valor != 'P' && valor != 'A') {
                        System.out.println(" Valor inválido. Ingrese P o A.");
                    }
                } while (valor != 'P' && valor != 'A');
                asistencia[i][j] = valor;
            }
        }
        System.out.println("Registro completado.");
    }

   
    public static void verAsistenciaIndividual(Scanner sc, char[][] asistencia, String[] estudiantes) {
        System.out.println("\n=== Ver asistencia individual ===");
        for (int i = 0; i < estudiantes.length; i++) {
            System.out.println((i + 1) + ". " + estudiantes[i]);
        }
        System.out.print("Seleccione estudiante: ");
        int idx = sc.nextInt() - 1;

        if (idx >= 0 && idx < NUM_ESTUDIANTES) {
            int presentes = 0, ausentes = 0;
            System.out.println("Asistencia de " + estudiantes[idx] + ":");
            for (int j = 0; j < DIAS_SEMANA; j++) {
                if (asistencia[idx][j] == 'P') {
                    presentes++;
                    System.out.println(" Día " + (j + 1) + ": Presente");
                } else {
                    ausentes++;
                    System.out.println(" Día " + (j + 1) + ": Ausente");
                }
            }
            System.out.println("Total presentes: " + presentes);
            System.out.println("Total ausentes: " + ausentes);
        } else {
            System.out.println("Estudiante no válido.");
        }
    }

    
    public static void verResumenGeneral(char[][] asistencia, String[] estudiantes) {
        System.out.println("\n=== Resumen general ===");

        
        for (int i = 0; i < NUM_ESTUDIANTES; i++) {
            int total = 0;
            for (int j = 0; j < DIAS_SEMANA; j++) {
                if (asistencia[i][j] == 'P') total++;
            }
            System.out.println(estudiantes[i] + " asistió " + total + " veces.");
        }

        System.out.print("Estudiantes con asistencia perfecta: ");
        boolean hayPerfectos = false;
        for (int i = 0; i < NUM_ESTUDIANTES; i++) {
            boolean perfecto = true;
            for (int j = 0; j < DIAS_SEMANA; j++) {
                if (asistencia[i][j] != 'P') {
                    perfecto = false;
                    break;
                }
            }
            if (perfecto) {
                System.out.print(estudiantes[i] + " ");
                hayPerfectos = true;
            }
        }
        if (!hayPerfectos) System.out.print("Ninguno");
        System.out.println();

      
        int maxAus = 0;
        int[] ausenciasPorDia = new int[DIAS_SEMANA];

        for (int j = 0; j < DIAS_SEMANA; j++) {
            int ausentes = 0;
            for (int i = 0; i < NUM_ESTUDIANTES; i++) {
                if (asistencia[i][j] == 'A') ausentes++;
            }
            ausenciasPorDia[j] = ausentes;
            if (ausentes > maxAus) {
                maxAus = ausentes;
            }
        }

        System.out.print("Día(s) con mayor número de ausencias (" + maxAus + "): ");
        for (int j = 0; j < DIAS_SEMANA; j++) {
            if (ausenciasPorDia[j] == maxAus) {
                System.out.print("Día " + (j + 1) + " ");
            }
        }
        System.out.println();
    }
}
