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
        synchronized (clientes) {
            if (clientes.size() >= Protocolo.MAXIMO) {
                return false;
            }
            clientes.add(cliente);
            return true;
        }
    }

    public boolean remover(ClienteHandler cliente) {
        synchronized (clientes) {
            return clientes.remove(cliente);
        }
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

    public boolean todosIdentificados() {
        synchronized (clientes) {
            if (clientes.size() < Protocolo.MINIMO) {
                return false;
            }
            for (ClienteHandler c : clientes) {
                if (c.getUsuario() == null) {
                    return false;
                }
            }
            return true;
        }
    }

    public boolean todosApostaram() {
        synchronized (clientes) {
            if (clientes.size() < Protocolo.MINIMO) {
                return false;
            }
            for (ClienteHandler c : clientes) {
                if (c.getUsuario() == null || c.getAposta() <= 0) {
                    return false;
                }
            }
            return true;
        }
    }

    public void fecharTodos() {
        List<ClienteHandler> copia;
        synchronized (clientes) {
            copia = new ArrayList<>(clientes);
            clientes.clear();
        }
        for (ClienteHandler c : copia) {
            c.encerrarSocket();
        }
    }
}
