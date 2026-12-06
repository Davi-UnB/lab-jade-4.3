package ex2;

import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.core.behaviours.TickerBehaviour;
import jade.lang.acl.ACLMessage;

/**
 * Exercício 2 (seções 4.3.2 e 4.3.3): receive() devolve null na hora, e block()
 * faz o behaviour "dormir" até chegar uma mensagem nova.
 */
public class Servidor extends Agent {

    // Quantas vezes o action() do servidor foi executado no último segundo
    private long execucoes = 0;

    @Override
    protected void setup() {
        addBehaviour(new ResponderEco());

        // Medidor: a cada 1 s mostra quantas vezes o action() rodou
        addBehaviour(new TickerBehaviour(this, 1000) {
            @Override
            protected void onTick() {
                System.out.println("[Servidor] action() executado " + execucoes + " vezes no último segundo");
                execucoes = 0;
                if (getTickCount() == 8) {
                    myAgent.doDelete();
                }
            }
        });
    }

    private class ResponderEco extends CyclicBehaviour {
        ResponderEco() {
            super(Servidor.this);
        }

        @Override
        public void action() {
            execucoes++;
            ACLMessage msg = myAgent.receive();
            if (msg != null) {
                System.out.println("[Servidor] Recebi: " + msg.getContent());
                ACLMessage eco = msg.createReply();
                eco.setPerformative(ACLMessage.INFORM);
                eco.setContent("eco: " + msg.getContent());
                myAgent.send(eco);
            } else {
                // TODO: o que o behaviour deve fazer quando não há mensagem?
                block();
            }
        }
    }
}
