import { useState } from "react"

interface Vehicle {
  id: string;
  make: string;
  model: string;
  transmission: string;
  licensePlate: string;
  seats: number;
  doors: number;
  payloadCapacity: number;
  cargoVolume: number;
  fuelType: "PETROL" | "DIESEL" | "ELECTRIC" | "HYBRID";
  status: "AVAILABLE" | "RENTED" | "MAINTENANCE";
}

const vehicles: Vehicle[] = [
  {
  id: "1",
  make: "Toyota",
  model: "Corolla",
  transmission: "Automatic",
  licensePlate: "ABC-123",
  seats: 5,
  doors: 4,
  payloadCapacity: 500,
  cargoVolume: 300,
  fuelType: "PETROL",
  status: "AVAILABLE"
  },
  {
    id: "2",
    make: "Honda",
    model: "Civic",
    transmission: "Manual",
    licensePlate: "XYZ-789",
    seats: 5,
    doors: 4,
    payloadCapacity: 450,
    cargoVolume: 280,
    fuelType: "PETROL",
    status: "AVAILABLE"
  },
  {
    id: "3",
    make: "Ford",
    model: "Focus",
    transmission: "Automatic",
    licensePlate: "LMN-456",
    seats: 5,
    doors: 4,
    payloadCapacity: 480,
    cargoVolume: 290,
    fuelType: "PETROL",
    status: "AVAILABLE"
  }
];


const VehicleItem = ({ vehicle, onSelect }: {
  vehicle: Vehicle;
  onSelect: () => void;
}) => (
  <div
    className="h-28 cursor-pointer rounded-2xl border border-gray-200
               border-l-4 border-l-teal-500 bg-white p-5
               shadow-sm transition-shadow hover:shadow-md"
    onClick={onSelect}
    role="button"
    tabIndex={0}
    onKeyDown={(event) => {
      if (event.key === "Enter" || event.key === " ") {
        event.preventDefault()
        onSelect()
      }
    }}
  >
    <div className="flex items-start justify-between gap-3">
      <div>
        <h3 className="text-xl font-bold text-gray-900">
          {vehicle.make}
        </h3>
        <p className="text-sm text-gray-500">
          {vehicle.model}
        </p>
      </div>

      <span className={`rounded-full px-3 py-1 text-xs font-semibold ${
        vehicle.status === "AVAILABLE"
          ? "bg-green-100 text-green-700"
          : "bg-gray-100 text-gray-600"
      }`}>
        {vehicle.status}
      </span>
    </div>
  </div>
)


const VehicleDetails = ({ vehicle, onSelect } : { vehicle: Vehicle; onSelect: () => void }) => (
<>  
  <div className="rounded-xl border border-gray-200 bg-white p-5 shadow-sm">

    <div className="flex items-start justify-between mb-4">
      <div>
        <h3 className="text-xl font-bold text-gray-900">
          {vehicle.make}
        </h3>
        <p className="text-sm text-gray-500">
          {vehicle.model}
        </p>
      </div>

      <span className={
        `rounded-full px-3 py-1 text-xs font-semibold ${
          vehicle.status === "AVAILABLE"
            ? "bg-green-100 text-green-700"
            : "bg-gray-100 text-gray-700"
        }`
      }>
        {vehicle.status}
      </span>
    </div>
      <div className="grid grid-cols-2 gap-3 border-t pt-4 text-sm">
        <div>
          <p className="text-gray-500">License Plate</p>
          <p className="font-medium">{vehicle.licensePlate}</p>
        </div>
        <div>
          <p className="text-gray-500">Seats</p>
          <p className="font-medium">{vehicle.seats}</p>
        </div>
        <div>
          <p className="text-gray-500">Doors</p>
          <p className="font-medium">{vehicle.doors}</p>
        </div>
        <div>
          <p className="text-gray-500">Fuel Type</p>
          <p className="font-medium">{vehicle.fuelType}</p>
        </div>
        <div>
          <p className="text-gray-500">Payload Capacity</p>
          <p className="font-medium">{vehicle.payloadCapacity}</p>
        </div>
        <div>
          <p className="text-gray-500">Cargo Volume</p>
          <p className="font-medium">{vehicle.cargoVolume}</p>
        </div>
      </div>

      <button
        type="button"
        onClick={onSelect}
        className="mt-4 w-full rounded-lg bg-teal-600 px-4 py-2
                  font-medium text-white hover:bg-teal-700"
      >
        Reserve Vehicle
      </button>

    </div>
  </>
)

const ReservationForm = ({ startDateTime, endDateTime, setStartDateTime, setEndDateTime, attempted }: { startDateTime: string, endDateTime: string, setStartDateTime: (value: string) => void, setEndDateTime: (value: string) => void, attempted: boolean }) => {

  return (
    <div className="rounded-xl border border-gray-200 bg-white p-5 shadow-sm">
      <h3 className="mb-4 text-xl font-bold text-gray-900">
        Reservation period
      </h3>

      <div className="flex flex-col gap-4">
        <div>
          <label htmlFor="start" className="mb-1 block text-sm font-medium">
            From
          </label>
          <input
            id="start"
            type="datetime-local"
            value={startDateTime}
            max={endDateTime}
            onChange={(event) => setStartDateTime(event.target.value)}
            className="w-full rounded-lg border border-gray-300 p-2"
          />
          {attempted && !startDateTime && (
            <p className="text-red-500 text-sm mt-1">Please enter a start date.</p>
          )}
        </div>

        <div>
          <label htmlFor="end" className="mb-1 block text-sm font-medium">
            Until
          </label>
          <input
            id="end"
            type="datetime-local"
            value={endDateTime}
            min={startDateTime}
            onChange={(event) => setEndDateTime(event.target.value)}
            className="w-full rounded-lg border border-gray-300 p-2"
          />
          {attempted && !endDateTime && (
            <p className="text-red-500 text-sm mt-1">Please enter an end date.</p>
          )}
          {startDateTime && endDateTime && new Date(startDateTime) >= new Date(endDateTime) && (
            <p className="text-red-500 text-sm mt-1">End date must be after start date.</p>
          )}
        </div>
      </div>
    </div>
  )
};

function reserveVehicle(startDateTime: string, endDateTime: string) {
  if (!startDateTime || !endDateTime || new Date(startDateTime) >= new Date(endDateTime)) {
    alert("Invalid reservation period!");
    return;
  } else {
    alert("Vehicle reserved successfully!");
  }
}

export default function HomePage() {
  const [attempted, setAttempted] = useState(false);
  const [selectedVehicleId, setSelectedVehicleId] = useState<string>("");
  const selectedVehicle = vehicles.find(vehicle => vehicle.id === selectedVehicleId);
  const [startDateTime, setStartDateTime] = useState("");
  const [endDateTime, setEndDateTime] = useState("");

  return (
    <>
    <nav className="flex items-center justify-between flex-wrap bg-teal-500 p-6">
      <div className="flex items-center flex-shrink-0 text-white mr-6">
        <svg className="fill-current h-8 w-8 mr-2" width="54" height="54" viewBox="0 0 54 54" xmlns="http://www.w3.org/2000/svg"><path d="M13.5 22.1c1.8-7.2 6.3-10.8 13.5-10.8 10.8 0 12.15 8.1 17.55 9.45 3.6.9 6.75-.45 9.45-4.05-1.8 7.2-6.3 10.8-13.5 10.8-10.8 0-12.15-8.1-17.55-9.45-3.6-.9-6.75.45-9.45 4.05zM0 38.3c1.8-7.2 6.3-10.8 13.5-10.8 10.8 0 12.15 8.1 17.55 9.45 3.6.9 6.75-.45 9.45-4.05-1.8 7.2-6.3 10.8-13.5 10.8-10.8 0-12.15-8.1-17.55-9.45-3.6-.9-6.75.45-9.45 4.05z"/></svg>
        <span className="font-semibold text-xl tracking-tight">Go - Car reservation</span>
      </div>
      <div className="block lg:hidden">
        <button className="flex items-center px-3 py-2 border rounded text-teal-200 border-teal-400 hover:text-white hover:border-white">
          <svg className="fill-current h-3 w-3" viewBox="0 0 20 20" xmlns="http://www.w3.org/2000/svg"><title>Menu</title><path d="M0 3h20v2H0V3zm0 6h20v2H0V9zm0 6h20v2H0v-2z"/></svg>
        </button>
      </div>
      <div className="w-full block flex-grow lg:flex lg:items-center lg:w-auto">
        <div className="text-sm lg:flex-grow">
        </div>
        <div>
          <a href="#" className="inline-block text-sm px-4 py-2 leading-none border rounded text-white border-white hover:border-transparent hover:text-teal-500 hover:bg-white mt-4 lg:mt-0">Admin</a>
        </div>
      </div>
    </nav>
    <div className="flex mx-20 my-20 grid grid-cols-2 gap-2 bg-gray-100">
      <div className="h-full grid place-items-left col-span-1 bg-gray-50">
        <div className="grid h-96 grid-cols-1 auto-rows-[minmax(5rem,1fr)] gap-2 overflow-y-auto">
          {vehicles.map((vehicle) => <VehicleItem key={vehicle.id} vehicle={vehicle} onSelect={() => setSelectedVehicleId(vehicle.id)} />)}
        </div>
      </div>
      <div className="col-span-1 bg-gray-50 gap-2 flex flex-col">
        {selectedVehicle && (
          <>
            <ReservationForm attempted={attempted} startDateTime={startDateTime} endDateTime={endDateTime} setStartDateTime={setStartDateTime} setEndDateTime={setEndDateTime} />
            <VehicleDetails vehicle={selectedVehicle} onSelect={() => {
              setAttempted(true);
              if (startDateTime && endDateTime && new Date(startDateTime) < new Date(endDateTime)) {
                reserveVehicle(startDateTime, endDateTime);
              }
            }} />
          </>
        )}
      </div>
      <div className="col-span-2 bg-gray-50">
        <p>Container 3</p>
      </div>
    </div>
    </>
  )
}