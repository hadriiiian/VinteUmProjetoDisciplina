// Java 21, Eclipse, sem Maven. Carrega Henny Penny de resources/fonts/ no boot.
package gui;

import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.GraphicsEnvironment;
import java.io.IOException;
import java.io.InputStream;

public class FonteLoader {

	private static boolean carregada = false;

	public static void carregar() {
		if (carregada) return;
		try (InputStream is = FonteLoader.class.getResourceAsStream("/fonts/HennyPenny-Regular.ttf")) {
			if (is == null) {
				System.err.println("[FONTE] HennyPenny-Regular.ttf não encontrado em resources/fonts/");
				return;
			}
			Font fonte = Font.createFont(Font.TRUETYPE_FONT, is);
			GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(fonte);
			carregada = true;
		} catch (FontFormatException | IOException e) {
			System.err.println("[FONTE] Erro ao carregar Henny Penny: " + e.getMessage());
		}
	}
}
