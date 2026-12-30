import { useEffect, useState } from "react"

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
  status: "AVAILABLE" | "RENTED";
}

const VehicleItem = ({ vehicle, onSelect, isSelected }: {
  vehicle: Vehicle;
  isSelected: boolean;
  onSelect: () => void;
}) => (
  <div
    className={`cursor-pointer border-b border-[#d9e4d9] px-4 py-4
      outline-[#1b5947] transition-colors
      ${isSelected ? "bg-[#dcefd5]" : "hover:bg-[#edf5e8]"}`}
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
<div className="grid flex-1 grid-cols-2 items-center gap-2 text-sm text-[#526c61] lg:grid-cols-[2fr_1fr_1fr_1.5fr_1fr]">
  <h3 className="col-span-2 text-base font-bold text-[#103f40] lg:col-span-1">
    {vehicle.make} {vehicle.model}
  </h3>
  <span>{vehicle.licensePlate}</span>
  <span>{vehicle.seats} seats</span>
  <span>{vehicle.transmission}</span>
  <span>{vehicle.fuelType}</span>
</div>

      <span className={`rounded-full px-3 py-1 text-base font-semibold ${
        vehicle.status === "AVAILABLE"
          ? "bg-[#e4f1e3] text-[#16553e]"
          : "bg-[#edf0ea] text-[#46594f]"
      }`}>
        {vehicle.status}
      </span>
    </div>
  </div>
)


const VehicleDetails = ({ vehicle, onSelect } : { vehicle: Vehicle; onSelect: () => void }) => (
<div className="mt-5 flex flex-wrap items-center justify-between gap-4 border-t border-[#d9e4d9] pt-5">
  <div>
    <h3 className="text-base font-bold text-[#103f40]">
      {vehicle.make} {vehicle.model}
    </h3>
    <p className="text-sm text-[#526c61]">
      {vehicle.licensePlate} · {vehicle.seats} seats · {vehicle.fuelType}
    </p>
  </div>

  <button
    type="button"
    onClick={onSelect}
    className="rounded-lg bg-[#1b5947] px-5 py-2 font-medium text-white hover:bg-[#0d3f36]"
  >
    Reserve
  </button>
</div>
)

const ReservationForm = ({ startDateTime, endDateTime, setStartDateTime, setEndDateTime, attempted }: { startDateTime: string, endDateTime: string, setStartDateTime: (value: string) => void, setEndDateTime: (value: string) => void, attempted: boolean }) => {

  return (

    <div>
      <h3 className="mb-4 text-xl font-bold text-[#103f40]">
        New Reservation
      </h3>

      <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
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
            className={`w-full rounded-lg border border-[#a4bcad] bg-[#f3f8f1] accent-[#1b5947] outline-[#1b5947] p-2 focus:text-[#103f40] ${startDateTime === "" ? "text-transparent" : "text-[#103f40]"}`}
          />
          {attempted && !startDateTime && (
            <p className="text-[#a1342c] text-sm mt-1">Please enter a start date.</p>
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
            className={`w-full rounded-lg border border-[#a4bcad] bg-[#f3f8f1] accent-[#1b5947] outline-[#1b5947] p-2 focus:text-[#103f40] ${startDateTime === "" ? "text-transparent" : "text-[#103f40]"}`}
          />
          {attempted && !endDateTime && (
            <p className="text-[#a1342c] text-sm mt-1">Please enter an end date.</p>
          )}
          {startDateTime && endDateTime && new Date(startDateTime) >= new Date(endDateTime) && (
            <p className="text-[#a1342c] text-sm mt-1">End date must be after start date.</p>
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
  const [employeeId, setEmployeeId] = useState("demo-employee-1");
  const [vehicles, setVehicles] = useState<Vehicle[]>([]);
  const [loading, setLoading] = useState(true);
  const [loadFailed, setLoadFailed] = useState(false);

  useEffect(() => {
    async function loadVehicles() {
      try {
        const response = await fetch("/vehicles");
        if (!response.ok) throw new Error(`HTTP ${response.status}`);

        const data: Vehicle[] = await response.json();
        if (!Array.isArray(data)) throw new Error("Expected a vehicle list");
        setVehicles(data);
      } catch {
        setLoadFailed(true);
      } finally {
        setLoading(false);
      }
    }

    loadVehicles();
  }, []);

  const [attempted, setAttempted] = useState(false);
  const [selectedVehicleId, setSelectedVehicleId] = useState("");
  const selectedVehicle = vehicles.find(vehicle => vehicle.id === selectedVehicleId);
  const [startDateTime, setStartDateTime] = useState("");
  const [endDateTime, setEndDateTime] = useState("");

  return (
    <div className="flex h-dvh flex-col">
    <nav className="flex items-center justify-between flex-wrap gap-3 bg-linear-to-br from-[#0d3f36] via-[#1b5947] to-[#447961] p-6 rounded xl">

      <div className="flex items-center flex-shrink-0 text-white mr-6">
        <svg className="fill-current h-8 w-8 mr-2" width="54" height="54" viewBox="0 0 54 54" xmlns="http://www.w3.org/2000/svg"><path d="M13.5 22.1c1.8-7.2 6.3-10.8 13.5-10.8 10.8 0 12.15 8.1 17.55 9.45 3.6.9 6.75-.45 9.45-4.05-1.8 7.2-6.3 10.8-13.5 10.8-10.8 0-12.15-8.1-17.55-9.45-3.6-.9-6.75.45-9.45 4.05zM0 38.3c1.8-7.2 6.3-10.8 13.5-10.8 10.8 0 12.15 8.1 17.55 9.45 3.6.9 6.75-.45 9.45-4.05-1.8 7.2-6.3 10.8-13.5 10.8-10.8 0-12.15-8.1-17.55-9.45-3.6-.9-6.75.45-9.45 4.05z"/></svg>
        <span className="font-semibold text-xl tracking-tight">Go - Car reservation</span>
      </div>
      <label className="ml-auto flex items-center gap-3 text-sm font-medium text-white">
        <span className="sr-only">Demo user</span>
        <select
          className="cursor-pointer rounded-md bg-[#e4f1e3] px-3 py-2 text-[#0d3f36] focus-visible:outline-2 focus-visible:outline-white"
          value={employeeId}
          onChange={(event) => {
            setEmployeeId(event.target.value);
            setSelectedVehicleId("");
            setStartDateTime("");
            setEndDateTime("");
            setAttempted(false);
          }}
        >
          <option value="demo-employee-1">Employee 1</option>
          <option value="demo-employee-2">Employee 2</option>
          <option value="demo-admin">Admin</option>
        </select>
      </label>
    </nav>
    <div className="my-5 min-h-0 flex flex-col gap-5 bg-[#f5f5ef]">
      <div className="col-span-2 bg-[#f5f5ef]">
        <p>Container 3</p>
      </div>


      <div className="rounded-xl border border-[#d9e4d9] bg-white p-5 shadow-sm">
        <ReservationForm attempted={attempted} startDateTime={startDateTime} endDateTime={endDateTime} setStartDateTime={setStartDateTime} setEndDateTime={setEndDateTime} />
        {selectedVehicle && (
          <VehicleDetails vehicle={selectedVehicle} onSelect={() => {
            setAttempted(true);
            if (startDateTime && endDateTime && new Date(startDateTime) < new Date(endDateTime)) {
              reserveVehicle(startDateTime, endDateTime);
            }
          }} />
        )}
      </div>


      <div className="flex min-h-56 flex-col rounded-xl border border-[#d9e4d9] bg-white p-5 shadow-sm">

        <h3 className="mb-4 text-xl font-bold text-[#103f40]">
        Available Vehicles
      </h3>
        <div className="grid min-h-0 grid-cols-1 auto-rows-max content-start overflow-y-auto [scrollbar-width:none]">

          {loading && <p role="status">Loading vehicles...</p>}
          {loadFailed && <p role="alert">Could not load vehicles. Please reload the page.</p>}
          {!loading && !loadFailed && vehicles.length === 0 && (
            <p role="status">No vehicles found.</p>
          )}
          {vehicles.map((vehicle) => <VehicleItem key={vehicle.id} vehicle={vehicle} isSelected={vehicle.id === selectedVehicleId} onSelect={() => setSelectedVehicleId(vehicle.id)} />)}
        </div>
      </div>
    </div>
    </div>
  )
}