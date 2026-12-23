package view;

import javax.swing.*;
import java.awt.*;
import java.util.function.Supplier;

public final class NavigationManager {
    private NavigationManager() { }

    public static void open(Component source, Supplier<? extends JFrame> frameSupplier) {
        Window current = SwingUtilities.getWindowAncestor(source);
        JFrame next = frameSupplier.get();

        if (current instanceof JFrame currentFrame && !(currentFrame instanceof LoginFrame)) {
            currentFrame.setTitle(next.getTitle());
            currentFrame.setContentPane(next.getContentPane());
            currentFrame.revalidate();
            currentFrame.repaint();
            next.dispose();
            return;
        }

        next.setExtendedState(JFrame.MAXIMIZED_BOTH);
        next.setVisible(true);

        if (current != null) {
            current.dispose();
        }
    }

    public static String getUserInfoText() {
        model.Kullanici aktif = service.Session.getAktifKullanici();
        String adSoyad = (aktif == null || aktif.getAdSoyad() == null || aktif.getAdSoyad().isBlank())
                ? "Kullanıcı"
                : aktif.getAdSoyad();
        String tarih = java.time.LocalDate.now()
                .format(java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy"));
        return adSoyad + " | " + tarih;
    }
}
