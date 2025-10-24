import java.io.Serializable;

public class Person implements Serializable {
    private int id;
    private String name, surname, login, password;

    public Person(){
        id = 0;
        name = "NO_NAME";
        surname = "NO_SURNAME";
        login = "NO_login";
        password = "NO_PASSWORD";
    }

    public Person(int id, String name, String surname, String login, String password){
        this.id = id;
        this.name = name;
        this. surname = surname;
        this.login = login;
        this.password = password;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }





    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSurname() {
        return surname;
    }

    public void setSurname(String surname) {
        this.surname = surname;
    }

    public String getlogin() {
        return login;
    }

    public void setlogin(String login) {
        this.login = login;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
