package ex1;

import jade.core.AID;   // você vai precisar dele no TODO 1
import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.core.behaviours.OneShotBehaviour;
import jade.lang.acl.ACLMessage;

import java.util.Date;  // você vai precisar dele no TODO 5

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

                // TODO 1: adicione dois destinatários: "receptor1" e "receptor2"
                //         (dica: new AID(nome, AID.ISLOCALNAME) e msg.addReceiver(...))
                msg.addReceiver(new AID("receptor1", AID.ISLOCALNAME));
                msg.addReceiver(new AID("receptor2", AID.ISLOCALNAME));
                // TODO 2: coloque no conteúdo o texto "A monitoria de EDA2 de amanhã será às 14h."
                msg.setContent( "A monitoria de EDA2 de amanhã será às 14h.");
                // TODO 3: defina a linguagem ("Português") e a ontologia ("monitoria")
                msg.setLanguage("Português");
                msg.setOntology( "monitoria");
                // TODO 4: defina o conversation-id ("aviso-monitoria") e o reply-with ("aviso-1")
                msg.setConversationId("aviso-monitoria");
                msg.setReplyWith("aviso-1");
                // TODO 5: defina o prazo de resposta (reply-by) para daqui a 1 hora
                //         (dica: msg.setReplyByDate(new Date(System.currentTimeMillis() + 60 * 60 * 1000)))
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
