package domain;

public class User extends Entity<Long>{
    private String username;
    private String city;
    private String password;

    public User(String username, String password,String city) {
        this.username = username;
        this.city = city;
        this.password = password;
    }
    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    @Override
    public String toString() {
        return "User{" + "username=" + username + ", city=" + city + ", password=" + password + '}';
    }

}
