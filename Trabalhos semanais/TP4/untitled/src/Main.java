import java.util.InputMismatchException;
import java.util.Scanner;

import cbook.Contact;
import cbook.ContactBook;
import cbook.ContactBookInList;
import exceptions.ContactAlreadyExistsException;
import exceptions.ContactNotFoundException;
import exceptions.EmptyBookException;

/**
 * Programa principal para a aplicacao ContactBook.
 */
public class Main {
	//Constantes que definem as mensagens para o utilizador
	public static final String CONTACT_ADDED = "Contact added.";
	public static final String CONTACT_REMOVED = "Contact removed.";
	public static final String CONTACT_UPDATED = "Contact updated.";

	public static final String PHONE_INVALID = "Not a valid phone number.";

	public static final String ERROR = "Unknown command.";
	public static final String EXIT = "Goodbye!";

	// Enumerado que define os comandos
	private enum Command {
		ADD_CONTACT("AC"), REMOVE_CONTACT("RC"), GET_PHONE("GP"), GET_EMAIL("GE"),
		SET_PHONE("SP"), SET_EMAIL("SE"), LIST_CONTACTS("LC"),
		QUIT("Q"), UNKNOWN_COMMAND("");

		private final String commandInputName;

		private Command(String commandInputName) {
			this.commandInputName = commandInputName;
		}

		public String getCommandInputName() {
			return commandInputName;
		}
	};

	/**
	 * Programa principal. Invoca interpretador de comandos.
	 * @param args - argumentos para execucao da aplicacao. Nao sao usados, neste programa.
	 */
	public static void main(String[] args) {
		Main.execute_commands();
	}

	/**
	 * Interpretador de comandos.
	 */
	private static void execute_commands() {
		Scanner in = new Scanner(System.in);
		ContactBook cBook = new ContactBookInList();
		Command comm = readCommand(in);
		while (!comm.equals(Command.QUIT)){
			switch (comm) {
			case ADD_CONTACT:
				addContact(in,cBook);
				break;
			case REMOVE_CONTACT:
				deleteContact(in,cBook);
				break;
			case GET_PHONE:
				getPhone(in,cBook);
				break;
			case GET_EMAIL:
				getEmail(in,cBook);
				break;
			case SET_PHONE:
				setPhone(in,cBook);
				break;
			case SET_EMAIL:
				setEmail(in,cBook);
				break;
			case LIST_CONTACTS:
				listAllContacts(cBook);
				break;
			default:
			}
			System.out.println();
			comm = readCommand(in);
		}
		System.out.println(EXIT);
		System.out.println();
		in.close();
	}

	/**
	 * Le o novo comando a executar.
	 * @param in input de onde os dados vao ser lidos.
	 */
	private static Command readCommand(Scanner in) {
		String input = in.nextLine().toUpperCase().trim();
		for (Command c :Command.values())
			if (c.getCommandInputName().equals(input))
				return c;
		return Command.UNKNOWN_COMMAND;
	}

	/**
	 * Adiciona um novo contacto, se ele ainda nao existir. Se ja existir, nao faz nada.
	 * @param in input de onde os dados vao ser lidos.
	 * @param cBook ContactBook no qual se pretende adicionar o contacto.
	 */
	private static void addContact(Scanner in, ContactBook cBook) {
		String name, email;
		int phone;
		name = in.nextLine();
		try {
			phone = in.nextInt(); in.nextLine();
			email = in.nextLine();
			try {
				cBook.addContact(name, phone, email);
				System.out.println(Main.CONTACT_ADDED);
			} catch (ContactAlreadyExistsException e) {
				System.out.println(e.getMessage());
			}
		} catch (InputMismatchException e) {
			in.nextLine();
			in.nextLine();
			System.out.println (PHONE_INVALID);
		}
	}

	/**
	 * Remove um contacto, se ele existir. Se nao ja existir, nao faz nada.
	 * @param in input de onde os dados vao ser lidos.
	 * @param cBook ContactBook no qual se pretende remover o contacto.
	 */
	private static void deleteContact(Scanner in, ContactBook cBook) {
		String name;
		name = in.nextLine();
		try {
			cBook.deleteContact(name);
			System.out.println(Main.CONTACT_REMOVED);
		} catch (ContactNotFoundException e) {
			System.out.println(e.getMessage());
		}
	}

	/**
	 * Consulta o telefone de um contacto, se ele existir. Se nao existir, nao faz nada.
	 * @param in input de onde os dados vao ser lidos.
	 * @param cBook ContactBook no qual se pretende consultar o telefone de um contacto.
	 */
	private static void getPhone(Scanner in, ContactBook cBook) {
		String name;
		name = in.nextLine();
		try {
			System.out.println(cBook.getPhone(name));
		} catch (ContactNotFoundException e) {
			System.out.println(e.getMessage());
		}
	}

	/**
	 * Consulta o email de um contacto, se ele existir. Se nao existir, nao faz nada.
	 * @param in input de onde os dados vao ser lidos.
	 * @param cBook ContactBook no qual se pretende consultar o email de um contacto.
	 */
	private static void getEmail(Scanner in, ContactBook cBook) {
		String name;
		name = in.nextLine();
		try {
			System.out.println(cBook.getEmail(name));
		} catch (ContactNotFoundException e) {
			System.out.println(e.getMessage());
		}
	}

	/**
	 * Altera o telefone de um contacto, se ele existir. Se nao existir, nao faz nada.
	 * @param in input de onde os dados vao ser lidos.
	 * @param cBook ContactBook no qual se pretende alterar o telefone de um contacto.
	 */
	private static void setPhone(Scanner in, ContactBook cBook) {
		String name = in.nextLine();
		try {
			int phone = in.nextInt();
			in.nextLine();
			try {
				cBook.setPhone(name, phone);
				System.out.println(Main.CONTACT_UPDATED);
			} catch (ContactNotFoundException e) {
				System.out.println(e.getMessage());
			}
		} catch (InputMismatchException e) {
			in.nextLine();
			System.out.println (PHONE_INVALID);
		}
	}

	/**
	 * Altera o email de um contacto, se ele existir. Se nao existir, nao faz nada.
	 * @param in input de onde os dados vao ser lidos.
	 * @param cBook ContactBook no qual se pretende alterar o email de um contacto.
	 */
	private static void setEmail(Scanner in, ContactBook cBook) {
		String name;
		String email;
		name = in.nextLine();
		email = in.nextLine();
		try {
			cBook.setEmail(name,email);
			System.out.println(Main.CONTACT_UPDATED);
		} catch (ContactNotFoundException e) {
			System.out.println(e.getMessage());
		}
	}

	/**
	 * Lista todos os contactos.
	 * @param cBook ContactBook no qual se pretende listar os contactos.
	 */
	private static void listAllContacts(ContactBook cBook) {
		try {
			java.util.Iterator<Contact> it = cBook.listContacts();
			while(it.hasNext())
				System.out.println(it.next());
		} catch (EmptyBookException e) {
			System.out.println(e.getMessage());
		}
	}
}
