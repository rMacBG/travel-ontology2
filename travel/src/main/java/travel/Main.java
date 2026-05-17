package travel;
import jade.core.Profile;
import jade.core.ProfileImpl;
import jade.core.Runtime;
import jade.wrapper.AgentContainer;
import jade.wrapper.AgentController;
import jade.wrapper.StaleProxyException;
public class Main {

	public static void main(String[] args) {
		Runtime runtime = Runtime.instance();
		
		Profile profile = new ProfileImpl();
		profile.setParameter(Profile.MAIN_HOST, "localhost");
		profile.setParameter(Profile.MAIN_PORT, "1091");
		profile.setParameter(Profile.GUI, "true");
		
		AgentContainer mainContainer = runtime.createMainContainer(profile);
		
		AgentController agency;
		try {
			agency = mainContainer.createNewAgent("Agency", TravelAgencyAgent.class.getName(), null);
			
			AgentController client = mainContainer.createNewAgent("Customer", ClientAgent.class.getName(), null);
			
			agency.start();
			client.start();
		} catch (StaleProxyException e) {
			
			e.printStackTrace();
		}
		
		
	}

}
