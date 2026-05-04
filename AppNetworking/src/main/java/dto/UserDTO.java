package dto;

import java.io.Serializable;

public class UserDTO implements Serializable {
    private String username;
    private String password;
    private String city;
    private Long id;

    public UserDTO(String username, String password, String city, Long id) {
        this.username = username;
        this.password = password;
        this.city = city;
        this.id = id;
    }

    public UserDTO() {

    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }
    public void setUsername(String username) {
        this.username = username;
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
}
