package app;

import javax.swing.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import model.Usuario;

public class Util {

    
    private static Usuario usuarioLogado;

    public static Usuario getUsuarioLogado() { return usuarioLogado; }
    public static void setUsuarioLogado(Usuario u) { usuarioLogado = u; }


    private static final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");

    
    public static Date toDate(String s) throws ParseException {
        return sdf.parse(s);
    }

    
    public static String toString(Date d) {
        return sdf.format(d);
    }

    
    public static void info(String msg) {
        JOptionPane.showMessageDialog(null, msg, "Informação", JOptionPane.INFORMATION_MESSAGE);
    }

    
    public static void error(String msg) {
        JOptionPane.showMessageDialog(null, msg, "Erro", JOptionPane.ERROR_MESSAGE);
    }

    public static boolean confirmar(String msg) {
        int op = JOptionPane.showConfirmDialog(null, msg, "Confirmar", JOptionPane.YES_NO_OPTION);
        return op == JOptionPane.YES_OPTION;
    }
}