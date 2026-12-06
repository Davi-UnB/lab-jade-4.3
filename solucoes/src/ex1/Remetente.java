package ex1;

import jade.core.AID;
import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.core.behaviours.OneShotBehaviour;
import jade.lang.acl.ACLMessage;

import java.util.Date;

/**
 * Exercício 1 (seções 4.3 e 4.3.1): montar e enviar uma ACLMessage com todos os campos.
 */
public class Remetente extends Agent {

    @Override
    protected void setup() {
        // Envia o aviso uma vez
        addBehaviour(new OneShotBehaviour(this) {
            @Override
            public void action() {
                ACLMessage msg = new ACLMessage(ACLMessage.INFORM);

                // TODO 1: destinatários
                msg.addReceiver(new AID("receptor1", AID.ISLOCALNAME));
                msg.addReceiver(new AID("receptor2", AID.ISLOCALNAME));

                // TODO 2: conteúdo
                msg.setContent("A monitoria de EDA2 de amanhã será às 14h.");

                // TODO 3: linguagem e ontologia
                msg.setLanguage("Português");
                msg.setOntology("monitoria");

                // TODO 4: campos de controle da conversa
                msg.setConversationId("aviso-monitoria");
                msg.setReplyWith("aviso-1");

                // TODO 5: prazo para resposta (daqui a 1 hora)
                msg.setReplyByDate(new Date(System.currentTimeMillis() + 60 * 60 * 1000));

                myAgent.send(msg);
                System.out.println("[Remetente] Aviso enviado.");
            }
        });

        // Mostra as confirmações que chegam (já pronto)
        addBehaviour(new CyclicBehaviour(this) {
            @Override
            public void action() {
                ACLMessage resposta = myAgent.receive();
                if (resposta != null) {
                    System.out.println("[Remetente] Resposta de " + resposta.getSender().getLocalName()
                            + ": " + ACLMessage.getPerformative(resposta.getPerformative())
                            + " \"" + resposta.getContent() + "\""
                            + " | conversation-id=" + resposta.getConversationId()
                            + " | in-reply-to=" + resposta.getInReplyTo());
                } else {
                    block();
                }
            }
        });
    }
}
