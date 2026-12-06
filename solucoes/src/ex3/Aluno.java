package ex3;

import jade.core.AID;
import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.core.behaviours.WakerBehaviour;
import jade.lang.acl.ACLMessage;

/**
 * Exercício 3: envia ao monitor, de uma vez, 3 dúvidas (REQUEST) e 3 avisos (INFORM).
 * Já pronto.
 */
public class Aluno extends Agent {

    private static final String[] DUVIDAS = {
            "O que é uma árvore AVL?", "O que é fator de balanceamento?", "Quando ocorre uma rotação dupla?"};
    private static final String[] AVISOS = {
            "Vou chegar 10 minutos atrasado.", "Trouxe a lista de exercícios.", "Preciso sair mais cedo."};

    @Override
    protected void setup() {
        // Depois de meio segundo, envia todas as mensagens de uma vez
        addBehaviour(new WakerBehaviour(this, 500) {
            @Override
            protected void onWake() {
                for (String duvida : DUVIDAS) {
                    enviar(ACLMessage.REQUEST, duvida);
                }
                for (String aviso : AVISOS) {
                    enviar(ACLMessage.INFORM, aviso);
                }
            }
        });

        // Mostra as respostas do monitor
        addBehaviour(new CyclicBehaviour(this) {
            @Override
            public void action() {
                ACLMessage resposta = myAgent.receive();
                if (resposta != null) {
                    System.out.println("[Aluno] Resposta do monitor: " + resposta.getContent());
                } else {
                    block();
                }
            }
        });
    }

    private void enviar(int performativa, String texto) {
        ACLMessage msg = new ACLMessage(performativa);
        msg.addReceiver(new AID("monitor", AID.ISLOCALNAME));
        msg.setContent(texto);
        send(msg);
        System.out.println("[Aluno] Enviei " + ACLMessage.getPerformative(performativa) + ": " + texto);
    }
}
