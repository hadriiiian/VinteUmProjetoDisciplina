package rede;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GerenciadorClientes {

    private final List<ClienteHandler> clientes = Collections.synchronizedList(new ArrayList<>());


    public int getQuantidade() {
        return clientes.size();
    }

    public List<ClienteHandler> getClientes() {
        return clientes;
    }

    public boolean adicionar(ClienteHandler cliente) {
    	if (clientes.size() >= Protocolo.MAXIMO)
    		return false;
    	clientes.add(cliente);
    	return true;
    }
    
    public boolean remover(ClienteHandler cliente) {
    	if (!clientes.contains(cliente))
    		return false;
    	clientes.remove(cliente);
    	return true;
    }
    
    public void broadcast(String mensagem, ClienteHandler remetente) {
        synchronized (clientes) {
            for (ClienteHandler c : clientes) {
                if (c != remetente) {
                    c.enviar(mensagem);
                }
            }
        }
    }

    public void broadcastTodos(String mensagem) {
        synchronized (clientes) {
            for (ClienteHandler c : clientes) {
                c.enviar(mensagem);
            }
        }
    }

    public boolean todosApostaram() {
        synchronized (clientes) {
            if (clientes.size() < Protocolo.MINIMO) {
                return false;
            }
            for (ClienteHandler c : clientes) {
                if (c.getAposta() <= 0) {
                    return false;
                }
            }
            return true;
        }
    }

    public boolean todosFinalizaram() {
        synchronized (clientes) {
            if (clientes.isEmpty()) return false;
            for (ClienteHandler c : clientes) {
                if (!c.isFinalizado()) {
                    return false;
                }
            }
            return true;
        }
    }
}
