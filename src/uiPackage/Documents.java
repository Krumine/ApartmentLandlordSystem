package uiPackage;

import service.ExportService;
import java.awt.*;
import java.nio.file.Path;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;

final class Documents {
    private Documents() { }
    static void save(Component owner,String title,String extension,String text) {
        JFileChooser chooser=new JFileChooser(); chooser.setDialogTitle(title);
        chooser.setFileFilter(new FileNameExtensionFilter(extension.toUpperCase()+" file",extension));
        chooser.setSelectedFile(new java.io.File("apartment-document."+extension));
        if (chooser.showSaveDialog(owner)!=JFileChooser.APPROVE_OPTION) return;
        Path path=chooser.getSelectedFile().toPath();
        if (!path.getFileName().toString().toLowerCase(java.util.Locale.ROOT).endsWith("."+extension)) path=Path.of(path+"."+extension);
        if (java.nio.file.Files.exists(path) && !Ui.confirm(owner,"Replace "+path.getFileName()+"?")) return;
        Path destination=path;
        Ui.async(owner,() -> { ExportService.write(destination,text); return destination; },
                result -> JOptionPane.showMessageDialog(owner,"Saved to "+result,"Export complete",JOptionPane.INFORMATION_MESSAGE));
    }
    static void show(Component owner,String title,String text) {
        JDialog dialog=new JDialog(SwingUtilities.getWindowAncestor(owner),title,Dialog.ModalityType.APPLICATION_MODAL);
        JPanel body=Ui.card(new BorderLayout(0,18));
        JTextArea area=new JTextArea(text,24,75); area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED,Font.PLAIN,13)); area.setBorder(new javax.swing.border.EmptyBorder(12,12,12,12));
        body.add(Ui.scroll(area));
        JButton save=Ui.button("Save text",true),close=Ui.button("Close",false);
        save.addActionListener(e -> save(dialog,title,"txt",text));
        close.addActionListener(e -> dialog.dispose()); body.add(Ui.actions(save,close),BorderLayout.SOUTH);
        dialog.setContentPane(body); dialog.pack(); dialog.setLocationRelativeTo(owner); dialog.setVisible(true);
    }
}
