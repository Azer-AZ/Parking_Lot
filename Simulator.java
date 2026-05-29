

/**
 * @author Mehrdad Sabetzadeh, University of Ottawa
 *
 */
public class Simulator {

	/**
	 * Length of car plate numbers
	 */
	public static final int PLATE_NUM_LENGTH = 3;

	/**
	 * Number of seconds in one hour
	 */
	public static final int NUM_SECONDS_IN_1H = 3600;

	/**
	 * Maximum duration a car can be parked in the lot
	 */
	public static final int MAX_PARKING_DURATION = 8 * NUM_SECONDS_IN_1H;

	/**
	 * Total duration of the simulation in (simulated) seconds
	 */
	public static final int SIMULATION_DURATION = 24 * NUM_SECONDS_IN_1H;

	/**
	 * The probability distribution for a car leaving the lot based on the duration
	 * that the car has been parked in the lot
	 */
	public static final TriangularDistribution departurePDF = new TriangularDistribution(0, MAX_PARKING_DURATION / 2,
			MAX_PARKING_DURATION);

	/**
	 * The probability that a car would arrive at any given (simulated) second
	 */
	private Rational probabilityOfArrivalPerSec;

	/**
	 * The simulation clock. Initially the clock should be set to zero; the clock
	 * should then be incremented by one unit after each (simulated) second
	 */
	private int clock;

	/**
	 * Total number of steps (simulated seconds) that the simulation should run for.
	 * This value is fixed at the start of the simulation. The simulation loop
	 * should be executed for as long as clock < steps. When clock == steps, the
	 * simulation is finished.
	 */
	private int steps;

	/**
	 * Instance of the parking lot being simulated.
	 */
	private ParkingLot lot;

	/**
	 * Queue for the cars wanting to enter the parking lot
	 */
	private Queue<Spot> incomingQueue;

	/**
	 * Queue for the cars wanting to leave the parking lot
	 */
	private Queue<Spot> outgoingQueue;

	/**
	 * @param lot   is the parking lot to be simulated
	 * @param steps is the total number of steps for simulation
	 */
	public Simulator(ParkingLot lot, int perHourArrivalRate, int steps) {
		//Exceptions for arrival rate
		if(perHourArrivalRate < 0){
			throw new IllegalArgumentException("Arrival rate cant be negative");
		}
		//Exceptions for arrival steps
		if(steps < 0){
			throw new IllegalArgumentException("Steps cant be negative");
		}
		if(lot==null){
			throw new IllegalArgumentException("The parking lot cant be null");
		}
		this.lot= lot;
		this.steps = steps;
		this.clock=0;

		this.probabilityOfArrivalPerSec= new Rational(perHourArrivalRate, 3600);

		incomingQueue = new LinkedQueue<>();
		outgoingQueue= new LinkedQueue<>();
	
	}


	/**
	 * Simulate the parking lot for the number of steps specified by the steps
	 * instance variable
	 * NOTE: Make sure your implementation of simulate() uses peek() from the Queue interface.
	 */
	public void simulate() {
		//Setting clock to 0
		clock=0;
		while(clock < steps){
			//Arrival of car
			if(RandomGenerator.eventOccurred(probabilityOfArrivalPerSec)){
				//generetae random plate num
				String randomLicencePla= RandomGenerator.generateRandomString(PLATE_NUM_LENGTH);
				//Car entering to park
				Car newCar= new Car(randomLicencePla);
				Spot newSpotAri= new Spot(newCar, clock);
				incomingQueue.enqueue(newSpotAri);
				
			}

			//Departure
			for(int i=0; i < lot.getOccupancy(); i++){
				Spot spot=  lot.getSpotAt(i);
				//Get the amount of time the car has been at that spot;
				int duration = clock - spot.getTimestamp();

				boolean leave = false;
				//Checking if the car has oevr stayed
				if(duration > MAX_PARKING_DURATION){
					leave = true;
				}
				else{
					leave= RandomGenerator.eventOccurred(departurePDF.pdf(duration));
				}

				if(leave){
					outgoingQueue.enqueue(spot);
					lot.remove(i);
					i--;
					
				}
			}
			if(!outgoingQueue.isEmpty()){
				outgoingQueue.dequeue();
			}

			if(!incomingQueue.isEmpty()){
				Spot spotInQueuePeek = incomingQueue.peek();
				Car  carPeekSpotInQueue= spotInQueuePeek.getCar();
					if(carPeekSpotInQueue == null){
						throw new NullPointerException("Car cant be null");
					}
					if(lot.attemptParking(carPeekSpotInQueue, clock)){
						lot.park(carPeekSpotInQueue, clock);


						incomingQueue.dequeue();
					
				}
			}
			clock++;

		}
		//throw new UnsupportedOperationException("This method has not been implemented yet!");
	
	}

	public int getIncomingQueueSize() {

		return incomingQueue.size();
		//throw new UnsupportedOperationException("This method has not been implemented yet!");
	
	}
}