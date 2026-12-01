package monopoly;

import java.util.Scanner;

public class ConsolaNormal implements Consola {
    private final Scanner scanner = new Scanner(System.in);

    @Override
    public void imprimir(String mensaje) {
        System.out.println(mensaje);
    }

    @Override
    public void imprimirNoNewLine(String mensaje) {
        System.out.print(mensaje);
    }

    @Override
    public String leer(String descripcion) {
        System.out.print(descripcion);
        return scanner.nextLine();
    }

    @Override
    public void warning(String mensaje) {
        System.out.println(Valor.YELLOW + mensaje + Valor.RESET);
    }

    @Override
    public void error(String mensaje) {
        System.out.println(Valor.RED + "ERROR: " + mensaje + Valor.RESET);
    }

    @Override
    public void tablero(Tablero tablero) {
        System.out.println(tablero);
    }
}
