package tema4.min2;

import java.io.PrintWriter;

public class User {
	String name;
	String color;
	PrintWriter pw;
	public User() {
		this.name="";
		this.color="";
		this.pw=null;
	}
	String getName() {
		return this.name;
	}
	String getColor() {
		return this.color;
	}
	PrintWriter getPW() {
		return this.pw;
	}
	void setPW(PrintWriter pw) {
		this.pw=pw;
	}
	void setName(String name) {
		this.name=name;
	}
	void setColor(int selection) {
		switch(selection) {
			case 1:
				//Verde
				this.color="\u001B[32m";
				break;
			case 2:
				//Amarillo
				this.color="\u001B[33m";
				break;
			case 3:
				//Azul
				this.color="\u001B[34m";
				break;
			case 4:
				//Morado
				this.color="\u001B[35m";
				break;
			case 5:
				//Cian
				this.color="\u001B[36m";
				break;
		}
	}
}
