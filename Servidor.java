package tema4.min2;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Servidor {
	static int PUERTO = 1234;
	private static List<User> users = new ArrayList<>();
	private static int color;

	private static String errorMessage(String content) {
		String message = "\u001B[31m" + content + "\u001B[0m";
		return message;
	}

	synchronized private static boolean checkUser(String name) {
		if (!users.stream().anyMatch(u -> u.getName().equalsIgnoreCase(name))) {
			return true;
		} else {
			return false;
		}
	}

	synchronized private static void addUser(User u) {
		users.add(u);
	}

	synchronized private static void launchMessage(String content, String name) {
		for (User u : users) {
			if (!u.getName().equals(name)) {
				PrintWriter pw = u.getPW();
				pw.println(content);
			}
		}
	}
	
	synchronized private static void launchPrivateMessage(String content, String name, String destination) {
		for (User u : users) {
			if (!u.getName().equals(name) && u.getName().equals(destination)) {
				PrintWriter pw = u.getPW();
				pw.println(content);
			}
		}
	}

	synchronized private static void exit(User user) {
		users.remove(user);
		for (User u : users) {
			PrintWriter pw = u.getPW();
			pw.println(user.getName() + " se ha desconectado.");
		}
	}

	synchronized private static void who(PrintWriter pw) {
		String mensaje = "";
		for (User u : users) {
			mensaje += u.getColor() + u.getName() + "\u001B[0m | ";
		}
		pw.println(mensaje);
	}

	private static void atenderPeticion(Socket conexion) {
		String hiloActual = Thread.currentThread().getName();
		System.err.println(hiloActual + " >>> Conexión recibida!");
		User u = null;
		boolean registrado = false;
		try(conexion;
				BufferedReader bf = new BufferedReader(new InputStreamReader(conexion.getInputStream(), StandardCharsets.UTF_8));
				PrintWriter pw = new PrintWriter(conexion.getOutputStream(), true,StandardCharsets.UTF_8)){
			
			pw.println("Introduce tu nombre: ");
			String name = bf.readLine();
			boolean check = checkUser(name);
			while(!check) {
				if(name.isEmpty()) {
					pw.println(errorMessage("El nombre no puede estar vacio"));
				} else if(!checkUser(name)) {
					pw.println(errorMessage("Error este nombre ya esta en uso prueba uno nuevo"));
				} else {
					check = true;
				}
			}
			check=false;
			u = new User();
			while(!check) {
				pw.println("1. Verde | 2. Amarillo | 3. Azul | 4. Morado | 5. Cian\nSelecciona un color: ");
				color = Integer.parseInt(bf.readLine());
				if(color<1||color>5) {
					pw.println(errorMessage("Caracter no reconocido"));
				}else {
					u.setName(name);
					u.setColor(color);
					u.setPW(pw);
					addUser(u);
					registrado=true;
					check=true;
				}
			}
			launchMessage(name+" ha entrado.", name);
			while(check) {
				String mensaje;
				while ((mensaje = bf.readLine()) != null) {
					System.err.println(name+": "+mensaje);
					if(mensaje.equals("EXIT")) {
						pw.close();
						conexion.close();
						check=false;
						break;
					}else if(mensaje.equals("WHO")) {
						who(pw);
					}else if(mensaje.startsWith("@")) {
						String[] mPriv = mensaje.split(" ");
						String content = "@"+u.getColor()+name+"\u001B[0m: "+mPriv[1];
						String[] mPrivUser=mPriv[0].split("@");
						launchPrivateMessage(content, u.getName(), mPrivUser[1]);
					}else {
						launchMessage(u.getColor()+name+"\u001B[0m: "+mensaje, u.getName());
					}
				}
				if(mensaje==null) {
					pw.close();
					conexion.close();
					check=false;
				}
			}
		}catch(IOException e){
			System.err.println(hiloActual + " >>> Error atendiendo la petición: " + e.getMessage());
		}finally{
			if (registrado) {
				exit(u);
			}
		}
	}

	public static void main(String[] args) {
		System.err.println("SERVIDOR >>> Arranca el servidor, espera petición");
		try (ServerSocket socketEscucha = new ServerSocket(PUERTO);
				ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
			while (true) {
				Socket conexion = socketEscucha.accept();
				executor.execute(() -> atenderPeticion(conexion));
			}
		} catch (IOException e) {
			System.err.println("SERVIDOR >>> Error al arrancar el servidor: " + e.getMessage());
		}
	}
}
