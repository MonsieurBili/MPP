package domain;

import jakarta.persistence.Column;
import jakarta.persistence.Table;

@jakarta.persistence.Entity
@Table(name="Users")
public class User extends Entity<Long>{

    @Column(name ="username")
    private String username;
    @Column(name="city")
    private String city;
    @Column(name ="password")
    private String password;

    public User(){}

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
