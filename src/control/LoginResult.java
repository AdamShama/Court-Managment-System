package control;

public class LoginResult {

    private boolean success;
    private String role;
    private int personId;

    public LoginResult(boolean success, String role, int personId) {
        this.success = success;
        this.role = role;
        this.personId = personId;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getRole() {
        return role;
    }

    public int getPersonId() {
        return personId;
    }
}