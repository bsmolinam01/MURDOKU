import java.util.Scanner;

public class Murdoku {

    static final int N = 7;

    // Elementos: 0 vacia, 1 silla, 2 alfombra, 3 arbol, 4 flores, 5 piedra, 6 mesa
    static final int VACIA = 0, SILLA = 1, ALFOMBRA = 2, ARBOL = 3, FLORES = 4, PIEDRA = 5, MESA = 6;
    // Zonas: 1 picnic, 2 jardin, 3 estanque, 4 cenador
    static final int PICNIC = 1, JARDIN = 2, ESTANQUE = 3, CENADOR = 4;

    // ===== DATOS DE EJEMPLO: sustituir por el tablero del PDF =====
    static final int[][] ELEMENTOS = {
        {0, 0, 4, 3, 0, 0, 0},
        {0, 1, 0, 0, 0, 5, 0},
        {2, 0, 0, 6, 0, 0, 1},
        {0, 0, 3, 0, 0, 2, 0},
        {0, 1, 0, 0, 4, 0, 0},
        {5, 0, 0, 2, 0, 3, 0},
        {0, 0, 1, 0, 0, 0, 4}
    };
    static final int[][] ZONAS = {
        {1, 1, 1, 1, 2, 2, 2},
        {1, 1, 1, 1, 2, 2, 2},
        {1, 1, 1, 3, 3, 2, 2},
        {4, 4, 3, 3, 3, 3, 2},
        {4, 4, 4, 3, 3, 3, 3},
        {4, 4, 4, 4, 3, 3, 3},
        {4, 4, 4, 4, 4, 3, 3}
    };
    // ==============================================================

    static final char[] LETRAS = {'A', 'B', 'C', 'D', 'E', 'F', 'V'};
    static final String[] NOMBRES = {"Avery", "Bruno", "Christian", "Daphne", "Ethan", "Fabian", "Vicky"};
    static final char[] SIMBOLOS = {'.', 'S', '=', 'T', '*', 'P', 'M'};
    static final String[] NOMBRES_ZONA = {"", "Picnic", "Jardin", "Estanque", "Cenador"};
    static final String[] COLORES = {"", "\u001B[32m", "\u001B[33m", "\u001B[36m", "\u001B[35m"};
    static final String RESET = "\u001B[0m";

    // Estado de la partida
    static final int[] filaPers = new int[7];
    static final int[] colPers = new int[7];
    static final char[][] tablero = new char[N][N]; // 0 = sin personaje

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        reiniciar();
        boolean terminado = false;

        while (!terminado) {
            mostrarTablero();
            mostrarPendientes();
            System.out.println("1) Colocar personaje  2) Retirar personaje  3) Resolver caso  0) Salir");
            System.out.print("Accion: ");
            int op = leerEntero(sc);

            switch (op) {
                case 1:
                    accionColocar(sc);
                    break;
                case 2:
                    accionRetirar(sc);
                    break;
                case 3:
                    terminado = accionResolver();
                    break;
                case 0:
                    System.out.println("Hasta luego.");
                    terminado = true;
                    break;
                default:
                    System.out.println("Opcion no valida.");
            }
        }
        sc.close();
    }

    // ---------- Inicializacion ----------
    static void reiniciar() {
        for (int i = 0; i < 7; i++) {
            filaPers[i] = -1;
            colPers[i] = -1;
        }
        for (int f = 0; f < N; f++) {
            for (int c = 0; c < N; c++) {
                tablero[f][c] = 0;
            }
        }
    }

    // ---------- Entrada ----------
    static int leerEntero(Scanner sc) {
        String s = sc.nextLine().trim();
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    static int indicePersonaje(String s) {
        if (s.length() != 1) return -1;
        char l = Character.toUpperCase(s.charAt(0));
        for (int i = 0; i < LETRAS.length; i++) {
            if (LETRAS[i] == l) return i;
        }
        return -1;
    }

    // ---------- Acciones ----------
    static void accionColocar(Scanner sc) {
        System.out.print("Letra del personaje: ");
        int p = indicePersonaje(sc.nextLine().trim());
        if (p < 0) {
            System.out.println("Personaje no valido.");
            return;
        }
        System.out.print("Fila (1-7): ");
        int f = leerEntero(sc) - 1;
        System.out.print("Columna (1-7): ");
        int c = leerEntero(sc) - 1;

        String error = validarMovimiento(p, f, c);
        if (error != null) {
            System.out.println("Movimiento rechazado: " + error);
        } else {
            filaPers[p] = f;
            colPers[p] = c;
            tablero[f][c] = LETRAS[p];
            System.out.println(NOMBRES[p] + " colocado/a.");
        }
    }

    static void accionRetirar(Scanner sc) {
        System.out.print("Letra del personaje a retirar: ");
        int p = indicePersonaje(sc.nextLine().trim());
        if (p < 0) {
            System.out.println("Personaje no valido.");
        } else if (filaPers[p] == -1) {
            System.out.println(NOMBRES[p] + " no esta colocado/a.");
        } else {
            tablero[filaPers[p]][colPers[p]] = 0;
            filaPers[p] = -1;
            colPers[p] = -1;
            System.out.println(NOMBRES[p] + " retirado/a.");
        }
    }

    /** Devuelve true si el caso queda resuelto. */
    static boolean accionResolver() {
        for (int i = 0; i < 7; i++) {
            if (filaPers[i] == -1) {
                System.out.println("Aun falta por colocar a " + NOMBRES[i] + ".");
                return false;
            }
        }
        for (int i = 0; i < 7; i++) {
            String err = cumplePista(i, filaPers[i], colPers[i]);
            if (err != null) {
                System.out.println("Pista incumplida por " + NOMBRES[i] + ": " + err);
                return false;
            }
        }
        int zonaV = ZONAS[filaPers[6]][colPers[6]];
        int cuenta = 0;
        int asesino = -1;
        for (int i = 0; i < 7; i++) {
            if (ZONAS[filaPers[i]][colPers[i]] == zonaV) {
                cuenta++;
                if (i != 6) asesino = i;
            }
        }
        if (cuenta != 2) {
            System.out.println("Vicky no esta sola con el asesino (hay " + cuenta + " personajes en su zona).");
            return false;
        }
        mostrarTablero();
        System.out.println("CASO RESUELTO! El asesino es " + NOMBRES[asesino] + " (" + LETRAS[asesino] + ").");
        return true;
    }

    // ---------- Validaciones ----------
    /** Devuelve null si es valido, o el motivo del rechazo. */
    static String validarMovimiento(int p, int f, int c) {
        if (filaPers[p] != -1) return NOMBRES[p] + " ya esta colocado/a.";
        if (!dentro(f, c)) return "coordenadas fuera del tablero.";
        if (tablero[f][c] != 0) return "la casilla ya contiene otro personaje.";
        if (!transitable(ELEMENTOS[f][c])) return "la casilla contiene un elemento no transitable.";
        if (filaOcupada(f)) return "ya hay otro personaje en esa fila.";
        if (columnaOcupada(c)) return "ya hay otro personaje en esa columna.";
        return cumplePista(p, f, c);
    }

    static boolean dentro(int f, int c) {
        return f >= 0 && f < N && c >= 0 && c < N;
    }

    static boolean transitable(int elem) {
        return elem == VACIA || elem == SILLA || elem == ALFOMBRA;
    }

    static boolean filaOcupada(int f) {
        for (int c = 0; c < N; c++) {
            if (tablero[f][c] != 0) return true;
        }
        return false;
    }

    static boolean columnaOcupada(int c) {
        for (int f = 0; f < N; f++) {
            if (tablero[f][c] != 0) return true;
        }
        return false;
    }

    /** Pista particular de cada personaje (V se comprueba al resolver). */
    static String cumplePista(int p, int f, int c) {
        int elem = ELEMENTOS[f][c];
        int zona = ZONAS[f][c];
        switch (p) {
            case 0: // Avery
                return elem == ALFOMBRA ? null : "Avery debe estar sobre una alfombra.";
            case 1: // Bruno
                return (elem == SILLA && zona == CENADOR) ? null : "Bruno debe estar sentado en una silla del Cenador.";
            case 2: // Christian
                return zona == PICNIC ? null : "Christian debe estar en la zona de Picnic.";
            case 3: // Daphne
                return (junto(f, c, FLORES) && junto(f, c, ARBOL)) ? null
                        : "Daphne debe estar junto a unas flores y junto a un arbol (misma zona).";
            case 4: // Ethan
                return elem == SILLA ? null : "Ethan debe estar sentado en una silla.";
            case 5: // Fabian
                if (zona != ESTANQUE) return "Fabian debe estar en el Estanque.";
                if (filaPers[4] == -1) return "Fabian debe estar al norte de Ethan: coloca antes a Ethan.";
                return f < filaPers[4] ? null : "Fabian debe estar al norte (fila superior) de Ethan.";
            default: // Vicky
                return null;
        }
    }

    /** Casilla adyacente (sin diagonales) con ese elemento y en la misma zona. */
    static boolean junto(int f, int c, int elemento) {
        int[] df = {-1, 1, 0, 0};
        int[] dc = {0, 0, -1, 1};
        for (int i = 0; i < 4; i++) {
            int nf = f + df[i];
            int nc = c + dc[i];
            if (dentro(nf, nc) && ELEMENTOS[nf][nc] == elemento && ZONAS[nf][nc] == ZONAS[f][c]) {
                return true;
            }
        }
        return false;
    }

    // ---------- Visualizacion ----------
    static void mostrarTablero() {
        System.out.println();
        System.out.print("    ");
        for (int c = 1; c <= N; c++) System.out.print(c + " ");
        System.out.println();
        for (int f = 0; f < N; f++) {
            System.out.print((f + 1) + " | ");
            for (int c = 0; c < N; c++) {
                char ch;
                if (tablero[f][c] != 0) {
                    ch = tablero[f][c];
                } else if (ELEMENTOS[f][c] != VACIA) {
                    ch = SIMBOLOS[ELEMENTOS[f][c]];
                } else if (filaOcupada(f) || columnaOcupada(c)) {
                    ch = 'X'; // se calcula al mostrar, no se guarda
                } else {
                    ch = '.';
                }
                System.out.print(COLORES[ZONAS[f][c]] + ch + RESET + " ");
            }
            System.out.println();
        }
        System.out.println("Zonas: " + COLORES[1] + "Picnic " + COLORES[2] + "Jardin "
                + COLORES[3] + "Estanque " + COLORES[4] + "Cenador" + RESET);
    }

    static void mostrarPendientes() {
        System.out.print("Sin colocar: ");
        boolean alguno = false;
        for (int i = 0; i < 7; i++) {
            if (filaPers[i] == -1) {
                System.out.print(LETRAS[i] + "(" + NOMBRES[i] + ") ");
                alguno = true;
            }
        }
        if (!alguno) System.out.print("ninguno");
        System.out.println();
    }
}