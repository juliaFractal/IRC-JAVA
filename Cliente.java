package tema4.min2;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class Cliente {
	public static void main(String[] args) {
		try(Scanner teclado = new Scanner(System.in)){
			try(Socket cliente = new Socket("localhost", 1234);
					BufferedReader bf = new BufferedReader(new InputStreamReader(cliente.getInputStream(), StandardCharsets.UTF_8));
					PrintWriter pw = new PrintWriter(cliente.getOutputStream(), true,StandardCharsets.UTF_8)){
	            Thread receptor = new Thread(() -> {
	                try {
	                    String mensaje;
	                    while ((mensaje = bf.readLine()) != null) {
	                        System.out.println(mensaje);
	                    }
	                } catch (IOException e) {
	                    System.err.println("Conexión cerrada");
	                }
	            });
	            receptor.start();

				while (teclado.hasNextLine()) {
	                String mensaje = teclado.nextLine();
	                pw.println(mensaje);
	                if (mensaje.equalsIgnoreCase("EXIT")) {
	                    break;
	                }
	            }
				
			} catch (UnknownHostException e) {
				e.printStackTrace();
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
	}
}
