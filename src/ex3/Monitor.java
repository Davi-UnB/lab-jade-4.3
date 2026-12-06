package ex3;

import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;
import jade.lang.acl.MessageTemplate;   // você vai precisar dele

/**
 * Exercício 3 (seção 4.3.4): dois servidores no mesmo agente.
 * Problema: os dois chamam receive() sem filtro. O que acontece com as mensagens?
 */
public class Monitor extends Agent {

    private int duvidasRespondidas = 0;

    @Override
    protected void setup() {
        addBehaviour(new ServidorDuvidas());
        addBehaviour(new ServidorAvisos());
    }

    /** Responde dúvidas (REQUEST). */
    private class ServidorDuvidas extends CyclicBehaviour {
        // TODO: crie aqui um MessageTemplate que aceite só mensagens REQUEST

        ServidorDuvidas() {
            super(Monitor.this);
        }

        @Override
        public void action() {
            ACLMessage msg = myAgent.receive();   // TODO: use o template aqui
            if (msg == null) {
                block();
                return;
            }
            if (msg.getPerformative() != ACLMessage.REQUEST) {
                System.out.println("[ServidorDuvidas] PEGUEI UMA MENSAGEM QUE NÃO ERA MINHA ("
                        + ACLMessage.getPerformative(msg.getPerformative()) + "): ela foi perdida!");
                return;
            }
            duvidasRespondidas++;
            System.out.println("[ServidorDuvidas] Dúvida recebida: " + msg.getContent());
            ACLMessage resposta = msg.createReply();
            resposta.setPerformative(ACLMessage.INFORM);
            resposta.setContent("Boa pergunta! Vamos ver isso na monitoria. (dúvida nº " + duvidasRespondidas + ")");
            myAgent.send(resposta);
        }
    }

    /** Registra avisos (INFORM). Não responde. */
    private class ServidorAvisos extends CyclicBehaviour {
        // TODO: crie aqui um MessageTemplate que aceite só mensagens INFORM

        ServidorAvisos() {
            super(Monitor.this);
        }

        @Override
        public void action() {
            ACLMessage msg = myAgent.receive();   // TODO: use o template aqui
            if (msg == null) {
                block();
                return;
            }
            if (msg.getPerformative() != ACLMessage.INFORM) {
                System.out.println("[ServidorAvisos] PEGUEI UMA MENSAGEM QUE NÃO ERA MINHA ("
                        + ACLMessage.getPerformative(msg.getPerformative()) + "): ela foi perdida!");
                return;
            }
            System.out.println("[ServidorAvisos] Aviso anotado: " + msg.getContent());
        }
    }
}
