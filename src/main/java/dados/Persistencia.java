package dados;

import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import java.io.Reader;

import modelo.Central;


public class Persistencia{
	
	private static final String ARQUIVO_PADRAO = "central.json";
	
	private final Path caminho;
	private Gson gson = new GsonBuilder().setPrettyPrinting().create();
	
	public Persistencia() {
		this(ARQUIVO_PADRAO);
	}
	
	public Persistencia (String caminhoArquivo) {
		this.caminho = Paths.get(caminhoArquivo);
	}
	
	
	// Salva central no json e devolve true caso tenha dado certo.
	public boolean salvarCentral(Central informacoes) {
		if (informacoes == null) {
			return false;
		}
	
		Path temporario = Paths.get(caminho.toString() + ".tmp");
		
		try {
			try (Writer escritor = Files.newBufferedWriter(temporario, StandardCharsets.UTF_8)) {
				gson.toJson(informacoes, escritor);
		}
		Files.move(temporario, caminho, StandardCopyOption.REPLACE_EXISTING);
					return true;
	} catch (IOException e) {
		System.err.println("Erro ao salvar " + caminho + ": " + e.getMessage());
		return false;
		
	}
	}
	
	public Central carregarCentral() {
		if (!Files.exists(caminho)) {
			return new Central();
		}
		
		try (Reader leitor = Files.newBufferedReader(caminho, StandardCharsets.UTF_8)) {
			Central central = gson.fromJson(leitor, Central.class);
			
			if (central == null) {
				return new Central();
			}
			
			central = corrigirListasNulas(central);
			
			central.getUsuarios().removeIf(u -> u == null);
		    central.getPartidas().removeIf(p -> p == null);
		    central.getAvisos().removeIf(a -> a == null);
		    central.getPartidasMultiplayer().removeIf(p -> p == null);
		    
		    return central;
		    
		} catch (IOException | JsonParseException e) {
			System.err.println("Erro ao carregar " + caminho + ": " + e.getMessage());
			return new Central();
		}
		
	}
	
	private Central corrigirListasNulas(Central central) {
		if(central.getUsuarios() == null) {
			central.setUsuarios(new java.util.ArrayList<>());
		}
		if (central.getPartidas() == null) {
			central.setPartidas(new java.util.ArrayList<>());
		}
		if (central.getAvisos() == null) {
			central.setAvisos(new java.util.ArrayList<>());
		}
		if (central.getPartidasMultiplayer() == null) {
			central.setPartidasMultiplayer(new java.util.ArrayList<>());
		}
		return central;
	}
	
}
