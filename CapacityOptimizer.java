public class CapacityOptimizer {
	private static final int NUM_RUNS = 10;

	private static final double THRESHOLD = 5.0d;

	public static int getOptimalNumberOfSpots(int hourlyRate) {
		int lotSize=1;
		double  QueueSizeSum=0;
		
		while(true){
			QueueSizeSum=0;
			//Lot capacity printing before simulation begin
			System.out.println("==== Setting lot capacity to:"+ lotSize +"====");
			//Loop for 10 simulation runs
			for(int i=0; i<NUM_RUNS; i++){
				long mainStart = System.currentTimeMillis();
				//Creating a brand new simulation at each loop cycle
				ParkingLot parki= new ParkingLot(lotSize);
				Simulator sim = new Simulator(parki, hourlyRate, 24 * 3600);

				sim.simulate();
				//Adds size of queue
				int simQueuLength=sim.getIncomingQueueSize();

				long mainEnd = System.currentTimeMillis();
				System.out.println("Simulation run " + (i+1)+ " (" + (mainEnd - mainStart)+"ms)" +"; Queue length at the end of simulation run: "+ simQueuLength );
				QueueSizeSum += simQueuLength;
			}
			//averageQueueSizeAfterSim = averageQueueSizeAfterSim/NUM_RUNS;
			double averageQueueSize= (double) QueueSizeSum / NUM_RUNS;
			
			if(averageQueueSize <= THRESHOLD){
				break;//Exit the while loop
			}else{
				lotSize+=1;
			}
	
	
	}
	return lotSize;
}

	public static void main(String args[]) {
	
		StudentInfo.display();

		long mainStart = System.currentTimeMillis();

		if (args.length < 1) {
			System.out.println("Usage: java CapacityOptimizer <hourly rate of arrival>");
			System.out.println("Example: java CapacityOptimizer 11");
			return;
		}

		if (!args[0].matches("\\d+")) {
			System.out.println("The hourly rate of arrival should be a positive integer!");
			return;
		}

		int hourlyRate = Integer.parseInt(args[0]);

		int lotSize = getOptimalNumberOfSpots(hourlyRate);

		System.out.println();
		System.out.println("SIMULATION IS COMPLETE!");
		System.out.println("The smallest number of parking spots required: " + lotSize);

		long mainEnd = System.currentTimeMillis();

		System.out.println("Total execution time: " + ((mainEnd - mainStart) / 1000f) + " seconds");

	}
}