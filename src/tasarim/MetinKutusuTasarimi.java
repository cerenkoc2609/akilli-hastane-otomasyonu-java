package tasarim;

import javax.swing.BorderFactory;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.Color;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

// Tasarım
// Metin kutusu, hatalı veride kırmızı kenarlık (hocamızın örneğinden uyarlandı)
public class MetinKutusuTasarimi extends JTextField {
    private Color pasifKenarlik = Tema.KART_KENARLIK;
    private Color aktifKenarlik = Tema.TURKUAZ;
    private boolean hatali = false;

    public MetinKutusuTasarimi(String baslangicMetni, int sutunSayisi) {
        super(baslangicMetni, sutunSayisi);

        setBackground(Tema.KART);
        setForeground(Tema.METIN_ANA);
        setCaretColor(Tema.TURKUAZ);
        setSelectionColor(Tema.SECIM);
        setFont(Tema.NORMAL);
        kenarlikAyarla(pasifKenarlik);

        // Kutuya tıklandığında ve çıkıldığında kenarlık rengini değiştirir
        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (!hatali) {
                    kenarlikAyarla(aktifKenarlik);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (!hatali) {
                    kenarlikAyarla(pasifKenarlik);
                }
            }
        });

        getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {
                hatayiTemizle();
            }

            public void removeUpdate(DocumentEvent e) {
                hatayiTemizle();
            }

            public void changedUpdate(DocumentEvent e) {
                hatayiTemizle();
            }
        });
    }

    public MetinKutusuTasarimi(int sutunSayisi) {
        this("", sutunSayisi);
    }

    public void hataliIsaretle() {
        hatali = true;
        kenarlikAyarla(Tema.KIRMIZI);
        requestFocus();
        selectAll();
    }

    private void hatayiTemizle() {
        if (hatali) {
            hatali = false;
            kenarlikAyarla(aktifKenarlik);
        }
    }

    private void kenarlikAyarla(Color renk) {
        // Dışta renkli ince çizgi + İçte metnin yapışmasını önleyen boşluk -padding özelliği
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(renk, 1),
                new EmptyBorder(7, 10, 7, 10)
        ));
    }
}
