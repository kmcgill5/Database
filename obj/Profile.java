package obj;

// class for editing users' information

public class Profile {
    private final String name;
    private final String email;
    private final String address;
    private final Long phone;
    private final String username;
    private final String plan;

    /* Creates a profile from the account and member fields */
    public Profile(String name, String email, String address, Long phone, String username, String plan) {
        this.name = name;
        this.email = email;
        this.address = address;
        this.phone = phone;
        this.username = username;
        this.plan = plan;
    }

    /** Returns the name. */
    public String getName() {
        return name;
    }

    /** Returns the email address. */
    public String getEmail() {
        return email;
    }

    /** Returns the address. */
    public String getAddress() {
        return address;
    }

    /** Returns the phone number, or null if none is stored. */
    public Long getPhone() {
        return phone;
    }

    /** Returns the username. */
    public String getUsername() {
        return username;
    }

    /** Returns the subscription plan name. */
    public String getPlan() {
        return plan;
    }
}
