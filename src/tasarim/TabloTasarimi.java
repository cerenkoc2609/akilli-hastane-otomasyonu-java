package tasarim;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.util.ArrayList;

// Tasarım
// Satırları sırayla beyaz ve açık renkli tablo
public class TabloTasarimi extends JTable {
    private ArrayList<Integer> ortaliSutunlar = new ArrayList<>();

    public TabloTasarimi(DefaultTableModel model) {
        super(model);

        setBackground(Tema.KART);
        setForeground(Tema.METIN_ANA);
        setFont(Tema.NORMAL);
        setRowHeight(36);
        setShowVerticalLines(false); // Dikey çizgileri kaldırır
        setGridColor(Tema.KART_KENARLIK);
        setSelectionBackground(Tema.SECIM);
        setSelectionForeground(Tema.METIN_ANA);
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        setFillsViewportHeight(true);

        // Sütun başlıklarının görünümü
        JTableHeader baslik = getTableHeader();
        baslik.setReorderingAllowed(false);
        baslik.setPreferredSize(new Dimension(0, 38));
        baslik.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, false, false, row, column);
                lbl.setOpaque(true);
                lbl.setBackground(Tema.TABLO_BASLIK);
                lbl.setForeground(Tema.METIN_IKINCIL);
                lbl.setFont(Tema.KALIN);
                lbl.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.KART_KENARLIK),
                        new EmptyBorder(0, 8, 0, 8)));
                if (ortaliSutunlar.contains(column)) {
                    lbl.setHorizontalAlignment(SwingConstants.CENTER);
                } else {
                    lbl.setHorizontalAlignment(SwingConstants.LEFT);
                }
                return lbl;
            }
        });

        // Hücrelerin zemin ve yazı renkleri
        setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, false, row, column);
                setBorder(new EmptyBorder(0, 8, 0, 8));

                // Satırlar sırayla beyaz ve açık renk
                if (!isSelected) {
                    if (row % 2 == 0) {
                        c.setBackground(Tema.KART);
                    } else {
                        c.setBackground(Tema.TABLO_ZEBRA);
                    }
                }
                c.setForeground(Tema.METIN_ANA);
                setFont(Tema.NORMAL);

                if (ortaliSutunlar.contains(column)) {
                    setHorizontalAlignment(SwingConstants.CENTER);
                } else {
                    setHorizontalAlignment(SwingConstants.LEFT);
                }

                if (value != null) {
                    Color ozelRenk = hucreRengi(value, column);
                    if (ozelRenk != null) {
                        c.setForeground(ozelRenk);
                        setFont(Tema.KALIN);
                    }
                }
                return c;
            }
        });
    }

    public Color hucreRengi(Object deger, int sutun) {
        return null;
    }

    public void sutunuOrtala(int sutun) {
        ortaliSutunlar.add(sutun);
    }

    public JScrollPane kaydirmaPaneliOlustur() {
        JScrollPane kaydirma = new JScrollPane(this);
        kaydirma.setBorder(BorderFactory.createEmptyBorder());
        kaydirma.getViewport().setBackground(Tema.KART);
        kaydirma.getVerticalScrollBar().setPreferredSize(new Dimension(10, 0));
        JPanel kose = new JPanel();
        kose.setBackground(Tema.TABLO_BASLIK);
        kaydirma.setCorner(JScrollPane.UPPER_RIGHT_CORNER, kose);
        return kaydirma;
    }
}
