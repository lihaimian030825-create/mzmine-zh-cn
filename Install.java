package zh;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.HexFormat;

/** Side-by-side installation for the original 4.12.1 portable Windows release. */
public final class Install {
    private static final String CFG = "cac21213b432eb3ca5e0330371457d7847624adf7d7bd59bcf0e3f6afc14ca96";
    private static final String EXE = "51e790aa7755d66fcd89fa450fde621d423fc6529cc8dc71afb7dab5dc450f55";

    private static void checkFile(Path p, String expected) throws Exception {
        if (!Files.isRegularFile(p, LinkOption.NOFOLLOW_LINKS)) throw new IOException("Missing " + p.getFileName());
        var hash = MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(p));
        if (!HexFormat.of().formatHex(hash).equals(expected))
            throw new IOException("Expected unmodified mzmine 4.12.1 portable files. Check " + p.getFileName());
    }
    private static void install(Path dir) throws Exception {
        Path root = dir.toRealPath();
        Path app = root.resolve("app");
        if (!app.toRealPath().equals(app)) throw new IOException("Please use an ordinary app folder.");
        Path exe = root.resolve("mzmine.exe"), cfg = app.resolve("mzmine.cfg");
        checkFile(exe, EXE);
        checkFile(cfg, CFG);
        Path helper = Path.of(Install.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        if (!Files.isRegularFile(helper)) throw new IOException("Run the installer from the JAR.");
        Path localized = root.resolve("mzmine-ZH.exe"), settings = app.resolve("mzmine-ZH.cfg");
        Path lang = root.resolve("zh-Hans");
        for (Path p : new Path[]{localized, settings, lang}) {
            if (Files.exists(p, LinkOption.NOFOLLOW_LINKS))
                throw new FileAlreadyExistsException("Already present. No files changed: " + p.getFileName());
        }
        String marker = "app.mainclass=io.mzio.mzminepro.MZmineProCore";
        String source = Files.readString(cfg, StandardCharsets.UTF_8);
        if (!source.contains(marker)) throw new IOException("Unexpected application entry.");
        String newConfig = source.replace(marker,
            "app.mainclass=zh.ZhView\napp.classpath=$APPDIR\\..\\zh-Hans\\zh-ui.jar");
        Files.createDirectory(lang);
        Files.copy(helper, lang.resolve("zh-ui.jar"));
        Files.writeString(settings, newConfig, StandardCharsets.UTF_8, StandardOpenOption.CREATE_NEW);
        Files.copy(exe, localized);
        System.out.println("Installed. Start mzmine-ZH.exe. Ctrl+Alt+L toggles language. Ctrl+Alt+G opens the glossary.");
    }
    public static void main(String[] args) {
        try {
            if (args.length != 1) throw new IllegalArgumentException("Supply one mzmine installation directory.");
            install(Path.of(args[0]));
        } catch (Exception e) {
            System.err.println("Installation stopped. " + e.getMessage());
            System.exit(1);
        }
    }
}
