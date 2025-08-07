import java.util.Scanner;


public class Main {
    //Constantes que definem os comandos
    public static final String FIND_USER = "CONSULTAPESSOA";
    public static final String REGISTER = "REGISTA";
    public static final String IS_FRIEND = "CONSULTAAMIZADE";
    public static final String ADD_FRIEND = "AMIGOS";
    public static final String GET_FRIENDS = "CONSULTAAMIGOS";
    public static final String SET_STATE = "NOVOESTADO";
    public static final String GET_STATE = "CONSULTAESTADO";
    public static final String LIST_USERS = "PESSOAS";
    public static final String QUIT = "SAIR";

    //Constantes que definem as mensagens para o utilizador
    public static final String COMMAND_ERROR = "UNKNOWN COMMAND.";
    public static final String USER_EXISTS = "Pessoa registada.";
    public static final String USER_NOT_FOUND = "Sem registo.";
    public static final String USER_ADDED = "Pessoa registada com sucesso.";
    public static final String ALREADY_FRIENDS = "Amizade existente.";
    public static final String NOT_FRIENDS = "Amizade inexistente.";
    public static final String FRIEND_ADDED = "Amizade criada.";
    public static final String FRIEND_ADD_ERROR = "Amizade invalida.";
    public static final String FRIEND_LIST_EMPTY = "Nao tem amigos registados.";
    public static final String FRIENDS_LIST = "Lista de amigos:";
    public static final String NEW_STATE = "Estado alterado.";
    public static final String EMPTY_USER_LIST = "Rede Social vazia.";
    public static final String USER_LIST = "Lista de pessoas registadas:";
    public static final String QUIT_MSG = "Adeus.";

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        SocialNetwork sn = new SocialNetworkClass();
        String comm = getCommand(in);

        while (!comm.equals(QUIT)) {
            switch (comm) {
                case FIND_USER:
                    findUser(in, sn);
                    break;
                case REGISTER:
                    registerUser(in, sn);
                    break;
                case IS_FRIEND:
                    isFriend(in, sn);
                    break;
                case ADD_FRIEND:
                    addFriend(in, sn);
                    break;
                case GET_FRIENDS:
                    getFriends(in, sn);
                    break;
                case SET_STATE:
                    setState(in, sn);
                    break;
                case GET_STATE:
                    getState(in, sn);
                    break;
                case LIST_USERS:
                    listUsers(sn);
                    break;
                default:
                    System.out.println(COMMAND_ERROR);
            }
            System.out.println();
            comm = getCommand(in);
        }
        System.out.println(QUIT_MSG);
        System.out.println();
        in.close();
    }

    private static String getCommand(Scanner in) {
        String input;

        input = in.nextLine().toUpperCase();
        return input;
    }

    private static void listUsers(SocialNetwork sn) {
        if (sn.isEmpty()) System.out.println(EMPTY_USER_LIST);
        else {
            Iterator it = sn.getUsers();
            System.out.println(USER_LIST);

            while (it.hasNext()) {
                User current = it.next();
                System.out.println(current.getName() + "; " + current.getEmail());
            }
        }
    }

    private static void getState(Scanner in, SocialNetwork sn) {
        String name = in.nextLine();
        if (sn.isEmpty()) System.out.println(USER_NOT_FOUND);
        else if (!sn.hasUser(name)) System.out.println(USER_NOT_FOUND);
        else {
            System.out.println(sn.getUserIT(name).getState());
        }
    }

    private static void setState(Scanner in, SocialNetwork sn) {
        String name = in.nextLine();
        String newState = in.nextLine();
        if (sn.isEmpty()) System.out.println(USER_NOT_FOUND);
        else if (!sn.hasUser(name)) System.out.println(USER_NOT_FOUND);
        else {
            sn.getUserIT(name).setState(newState);
            System.out.println(NEW_STATE);
        }
    }

    private static void getFriends(Scanner in, SocialNetwork sn) {
        String name = in.nextLine();
        if (sn.isEmpty()) System.out.println(USER_NOT_FOUND);
        else if (!sn.hasUser(name)) System.out.println(USER_NOT_FOUND);
        else if (sn.isFriendListEmpty(name)) {
            System.out.println(FRIEND_LIST_EMPTY);
        } else {
            Iterator it = sn.getFriends(name);
            System.out.println(FRIENDS_LIST);

            while (it.hasNext()) {
                User current = it.next();
                System.out.println(current.getName() + "; " + current.getEmail());
            }
        }

    }

    private static void addFriend(Scanner in, SocialNetwork sn) {
        String name = in.nextLine();
        String friendToAdd = in.nextLine();
        if (sn.isEmpty()) System.out.println(USER_NOT_FOUND);
        else if (!sn.hasUser(name) || !sn.hasUser(friendToAdd)) System.out.println(USER_NOT_FOUND);
        else if (sn.getUserIT(name).isFriend(sn.getUserIT(friendToAdd))) System.out.println(ALREADY_FRIENDS);
        else if (name.equals(friendToAdd)) System.out.println(FRIEND_ADD_ERROR);
        else {
            sn.addFriend(name, friendToAdd);
            System.out.println(FRIEND_ADDED);
        }
    }

    private static void isFriend(Scanner in, SocialNetwork sn) {
        String name = in.nextLine();
        String friendToAdd = in.nextLine();
        if (sn.isEmpty()) System.out.println(NOT_FRIENDS);
        else if (!sn.hasUser(name) || !sn.hasUser(friendToAdd)) System.out.println(NOT_FRIENDS);
        else if (sn.getUserIT(name).isEmpty() || sn.getUserIT(friendToAdd).isEmpty()) System.out.println(NOT_FRIENDS);
        else if (sn.getUserIT(name).isFriend(sn.getUserIT(friendToAdd))) System.out.println(ALREADY_FRIENDS);
        else {
            System.out.println(NOT_FRIENDS);
        }

    }

    private static void registerUser(Scanner in, SocialNetwork sn) {
        String name = in.nextLine();
        String email = in.nextLine();
        String state = in.nextLine();
        if (sn.isEmpty()) {
            sn.addUser(name, email, state);
            System.out.println(USER_ADDED);
        } else if (sn.hasUser(name)) System.out.println(USER_EXISTS);
        else {
            sn.addUser(name, email, state);
            System.out.println(USER_ADDED);
        }
    }

    private static void findUser(Scanner in, SocialNetwork sn) {
        String name = in.nextLine();
        if (sn.isEmpty()) System.out.println(USER_NOT_FOUND);
        else if (!sn.hasUser(name)) System.out.println(USER_NOT_FOUND);
        else {
            System.out.println(USER_EXISTS);
        }
    }

}