package ex1;

import jade.core.AID;
import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;

import java.util.Iterator;

/**
 * Exercício 1: mostra cada campo da mensagem recebida e responde com createReply().
 * Este agente já está pronto: ele serve para você OBSERVAR a mensagem.
 */
public class Receptor extends Agent {

    @Override
    protected void setup() {
        addBehaviour(new CyclicBehaviour(this) {
            @Override
            public void action() {
                ACLMessage msg = myAgent.receive();
                if (msg == null) {
                    block();
                    return;
                }

                StringBuilder destinatarios = new StringBuilder();
                Iterator<?> it = msg.getAllReceiver();
                while (it.hasNext()) {
                    destinatarios.append(((AID) it.next()).getLocalName()).append(" ");
                }

                String eu = getLocalName();
                System.out.println("[" + eu + "] ---------- mensagem recebida ----------");
                System.out.println("[" + eu + "] performativa    : " + ACLMessage.getPerformative(msg.getPerformative()));
                System.out.println("[" + eu + "] sender          : " + msg.getSender().getLocalName());
                System.out.println("[" + eu + "] receivers       : " + destinatarios.toString().trim());
                System.out.println("[" + eu + "] content         : " + msg.getContent());
                System.out.println("[" + eu + "] language        : " + msg.getLanguage());
                System.out.println("[" + eu + "] ontology        : " + msg.getOntology());
                System.out.println("[" + eu + "] conversation-id : " + msg.getConversationId());
                System.out.println("[" + eu + "] reply-with      : " + msg.getReplyWith());
                System.out.println("[" + eu + "] reply-by        : " + msg.getReplyByDate());

                // createReply() já preenche: destinatário, conversation-id e in-reply-to
                ACLMessage confirmacao = msg.createReply();
                confirmacao.setPerformative(ACLMessage.CONFIRM);
                confirmacao.setContent("Recebido por " + eu);
                myAgent.send(confirmacao);
            }
        });
    }
}
