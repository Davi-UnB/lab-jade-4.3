package ex5;

import jade.core.AID;
import jade.core.Agent;
import jade.core.behaviours.WakerBehaviour;
import jade.lang.acl.ACLMessage;

/** Exercício 5: depois de 3 segundos, manda uma mensagem ao relógio (já pronto). */
public class Provocador extends Agent {

    @Override
    protected void setup() {
        addBehaviour(new WakerBehaviour(this, 3000) {
            @Override
            protected void onWake() {
                ACLMessage msg = new ACLMessage(ACLMessage.INFORM);
                msg.addReceiver(new AID("relogio", AID.ISLOCALNAME));
                msg.setContent("acorda!");
                myAgent.send(msg);
                System.out.println("[Provocador] Mensagem enviada.");
            }
        });
    }
}
