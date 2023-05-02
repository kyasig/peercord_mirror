package api;

import data.ServerConfig;
import exception.ServerException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.time.Instant;

import static api.AuthenticationUtil.hashPassword;
import static api.AuthenticationVersions.PASSWORD_STORAGE_VERSION_1;
import static database.DatabaseUtils.bytesToHex;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class AuthenticationUtilTest {

    @BeforeEach
    void setUp() {}

    @Test
    @DisplayName("Ensure the password hashing function outputs the correct hash")
    void testHashPassword() throws ServerException {
        ServerConfig.load();
        // FDBA1C8715929B7A3C8B9F5FC29486CDD3D34A2362871B585BF7EC885960BF78350CA8EC38F4721E9F4388393CA1ECBA61E586FD994F2EF9E261C440CDB8CA4B
        byte[] salt = new byte[] {-3, -70, 28, -121, 21, -110, -101, 122, 60, -117, -97, 95, -62, -108, -122, -51, -45, -45, 74, 35, 98, -121, 27, 88, 91, -9, -20, -120, 89, 96, -65, 120, 53, 12, -88, -20, 56, -12, 114, 30, -97, 67, -120, 57, 60, -95, -20, -70, 97, -27, -122, -3, -103, 79, 46, -7, -30, 97, -60, 64, -51, -72, -54, 75};
        // 58296A9D3A11E7CC5ECD59AA348426873FD7CAC734710D4DDDA3DE8E7D86DD6BF5C7E55EA1BEC089F1E9E4F72A01F537DC0FA03E72A8131FD255357E3E9F1D3B
        byte[] pepper = new byte[] {88, 41, 106, -99, 58, 17, -25, -52, 94, -51, 89, -86, 52, -124, 38, -121, 63, -41, -54, -57, 52, 113, 13, 77, -35, -93, -34, -114, 125, -122, -35, 107, -11, -57, -27, 94, -95, -66, -64, -119, -15, -23, -28, -9, 42, 1, -11, 55, -36, 15, -96, 62, 114, -88, 19, 31, -46, 85, 53, 126, 62, -97, 29, 59};

        // 7665727973336375726550612424776F724421
        String password = "verys3curePa$$worD!";

        System.out.println("password: " + password);
        System.out.println("password (hex encoded): " + bytesToHex(password.getBytes(StandardCharsets.UTF_8)));
        System.out.println("salt: " + bytesToHex(salt));
        System.out.println("pepper: " + bytesToHex(pepper));
        System.out.println("Hashing...");
        Instant start;
        Instant end;

        start = Instant.now();
        String oneIter = bytesToHex(hashPassword(password, salt, pepper, PASSWORD_STORAGE_VERSION_1, 1));
        end = Instant.now();
        long oneIterTime = end.minusMillis(start.toEpochMilli()).toEpochMilli();

        start = Instant.now();
        String twoIter = bytesToHex(hashPassword(password, salt, pepper, PASSWORD_STORAGE_VERSION_1, 2));
        end = Instant.now();
        long twoIterTime = end.minusMillis(start.toEpochMilli()).toEpochMilli();

        start = Instant.now();
        String ttfIter = bytesToHex(hashPassword(password, salt, pepper, PASSWORD_STORAGE_VERSION_1, 1024));
        end = Instant.now();
        long ttfIterTime = end.minusMillis(start.toEpochMilli()).toEpochMilli();

        start = Instant.now();
        String tthIter = bytesToHex(hashPassword(password, salt, pepper, PASSWORD_STORAGE_VERSION_1, 10000));
        end = Instant.now();
        long tthIterTime = end.minusMillis(start.toEpochMilli()).toEpochMilli();

        System.out.println("1 iteration in " + oneIterTime + " milliseconds: " + oneIter);
        assertEquals("523BEBD8C67C84F1116E9F05377AE2823AAC3339A2A063F98B89D8CD49FF47BEFC2139B8E075D71BD94E53EF9C6B88FB2112CC14E0C07718894A1523C17D42FB", oneIter);
        System.out.println("2 iterations in " + twoIterTime + " milliseconds: " + twoIter);
        assertEquals("F3D17A766378923892BE8FA4E10E249890030601162E73A28DCBE114701B87534E5E55C46258EA486F6DA08C31710ABE40612DF3C10CDB64FA3E2154A11C1878", twoIter);
        System.out.println("1024 iterations in " + ttfIterTime + " milliseconds: " + ttfIter);
        assertEquals("271090922DF502E2036275709500165A278A3146D02DC1847D316F3DE871136F99F3FA750F5F741459503DEF1C94116B7D3345D5380D5911F47ACE0A226072A2", ttfIter);
        System.out.println("10000 iterations in " + tthIterTime + " milliseconds: " + tthIter);
        assertEquals("B3F0401468C6B69D00AE3FBDFD0CAF784B9F5552D7704D7D9AA015E5EE29643E09826725BE480BF0D1F67AA20D9E33A990BE8D9CD5E6267EAD05FAA6A74CB545", tthIter);

        // I spent more time writing this test than I did coding the function
    }
}
