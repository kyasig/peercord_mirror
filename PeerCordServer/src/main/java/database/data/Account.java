package database.data;

public record Account(String uuid, String email, byte[] hash, int iterations, byte[] salt, int algo, boolean change_password, String[] rooms, String[] friends, SecuredToken[] tokens) {

}
