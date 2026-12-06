package ex2;

import jade.core.AID;
import jade.core.Agent;
import jade.core.behaviours.TickerBehaviour;
import jade.lang.acl.ACLMessage;

/** Exercício 2: envia uma mensagem ao servidor a cada 2 segundos (já pronto). */
public class Emissor extends Agent {

    @Override
    protected void setup() {
        addBehaviour(new TickerBehaviour(this, 2000) {
            @Override
            protected void onTick() {
                ACLMessage msg = new ACLMessage(ACLMessage.REQUEST);
                msg.addReceiver(new AID("servidor", AID.ISLOCALNAME));
                msg.setContent("mensagem " + getTickCount());
                myAgent.send(msg);
                if (getTickCount() == 3) {
                    stop();
                }
            }
        });
    }
}
