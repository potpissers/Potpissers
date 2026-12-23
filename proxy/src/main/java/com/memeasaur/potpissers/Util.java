package com.memeasaur.potpissers;

import javax.crypto.Mac;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.function.Consumer;
import org.jooq.Configuration;
import org.jooq.SQLDialect;
import org.jooq.impl.DSL;

import static com.memeasaur.potpissers.Listeners.*;

public class Util {
    public static void executeQueryOptionalRunnable(Consumer<Configuration> query, Runnable optionalClosingLambda) {
        proxy.getScheduler().buildTask(plugin, () -> {
            query.accept(postgres());
            if (optionalClosingLambda != null)
                optionalClosingLambda.run();
        }).schedule();
    }
    public static Configuration postgres() {
        return DSL.using(PQ_POOL, SQLDialect.POSTGRES).configuration();
    }

    private static final SecretKey IP_REFERRAL_IP_HMAC_KEY = new SecretKeySpec(System.getenv("JAVA_AES_IP_REFERRAL_IP_KEY").getBytes(StandardCharsets.UTF_8), "HmacSHA256");
    public static byte[] getIpBytes(String ip) { // TODO -> module or whatever to share functions with plugin
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(IP_REFERRAL_IP_HMAC_KEY);
            return mac.doFinal(ip.getBytes(StandardCharsets.UTF_8));
        } catch (InvalidKeyException | NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }
}
