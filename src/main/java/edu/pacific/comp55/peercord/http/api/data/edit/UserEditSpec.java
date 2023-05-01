package edu.pacific.comp55.peercord.http.api.data.edit;

public class UserEditSpec {
    private String username;
    private String about;
    private String icon;

    public UserEditSpec() {
        username = null;
        about = null;
        icon = null;
    }

    public UserEditSpec editUsername(String newUsername) {
        username = newUsername;
        return this;
    }

    public UserEditSpec editAbout(String newAbout) {
        about = newAbout;
        return this;
    }

    public UserEditSpec editIcon(String newIcon) {
        icon = newIcon;
        return this;
    }

    public String getUsername() {
        return username;
    }

    public String getAbout() {
        return about;
    }

    public String getIcon() {
        return icon;
    }
}
