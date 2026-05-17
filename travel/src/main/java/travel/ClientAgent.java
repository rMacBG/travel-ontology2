package travel;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import jade.core.AID;
import jade.core.Agent;
import jade.core.behaviours.Behaviour;
import jade.core.behaviours.OneShotBehaviour;
import jade.domain.DFService;
import jade.domain.FIPAException;
import jade.domain.FIPAAgentManagement.DFAgentDescription;
import jade.domain.FIPAAgentManagement.ServiceDescription;
import jade.lang.acl.ACLMessage;
import jade.lang.acl.MessageTemplate;
import travel.clients.ClientGUI;

public class ClientAgent extends Agent{
	
	private ClientGUI gui;
	private String searchedDestination;
	private AID agency;
	//comment
	@Override
	protected void setup() {
		gui = new ClientGUI(this);
	}

	public void searchDestination(String search) {
		this.searchedDestination = search;
		addBehaviour(travelQuest);
		
	}
	
	private OneShotBehaviour travelQuest = new OneShotBehaviour() {
		
		@Override
		public void action() {
			DFAgentDescription da = new DFAgentDescription();
			ServiceDescription sd = new ServiceDescription();
			sd.setType("travel");
			da.addServices(sd);
			
			try {
				DFAgentDescription[] descriptions = DFService.search(myAgent, da);
				
				if(descriptions.length > 0 ) {
					agency = descriptions[0].getName();
					addBehaviour(new SearchForDestination());
				}
				else {
					System.out.println("No agencies!");
				}
			} catch (FIPAException e) {
				
				e.printStackTrace();
			}
		}
	};
	
	private class SearchForDestination extends Behaviour {
		int step = 0;
		MessageTemplate mt;
		@Override
		public void action() {
			
			switch(step) {
			case 0:
				
				ACLMessage cfp = new ACLMessage(ACLMessage.CFP);
				cfp.addReceiver(agency);
				cfp.setContent(searchedDestination);
				cfp.setConversationId("ye ye");
				
				mt  = MessageTemplate.MatchConversationId("ye ye");
				
				send(cfp);
				step++;
				break;
				
			case 1:
				ACLMessage reply = receive(mt);
				if(reply == null) {
					block();
					return;
				}
					if(reply.getPerformative()== ACLMessage.PROPOSE) {
						ObjectMapper mapper = new ObjectMapper();
						
						Destination res = null;
						
							try {
								res = mapper.readValue(reply.getContent(),
													   Destination.class);
							} catch (JsonMappingException e) {
								
								e.printStackTrace();
							} catch (JsonProcessingException e) {
								
								e.printStackTrace();
							}
						
						gui.showResult(res.toString());
						
					}
					
						else {
						gui.showResult("nah that ain't it bruv, we got somthn better" + reply.getContent());
					}
			}
		}
		@Override
		
		public boolean done() {
			if(step == 2)
				return true;
			return false;
		}
	}

}


