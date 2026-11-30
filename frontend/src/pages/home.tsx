import { useState } from "react"
import powerAppsLogo from "/power-apps.svg"
import reactLogo from "@/assets/react.svg"
import { Button } from "@/components/ui/button"
import { Card, CardContent } from "@/components/ui/card"
import { ModeToggle } from "@/components/mode-toggle"
import { toast } from "sonner"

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
]

const VehicleItem = ({ vehicle, onSelect } : { vehicle: Vehicle; onSelect: () => void }) => (
  <p key={vehicle.id}>
    Vehicle: {vehicle.id} - {vehicle.make} {vehicle.model} {vehicle.licensePlate} {vehicle.status}
    <button onClick={onSelect}>Auswählen</button>
  </p>
)


export default function HomePage() {
  const [count, setCount] = useState(0)
  const [selectedVehicleId, setSelectedVehicleId] = useState<string>("")

  return (
    <div className="h-full grid place-items-center">
      <div className="w-full max-w-7xl px-8 text-center flex flex-col items-center space-y-6">

        <div className="flex items-center justify-center space-x-8">
          <a href="https://github.com/microsoft/PowerAppsCodeApps" target="_blank" rel="noreferrer noopener">
            <img
              src={powerAppsLogo}
              className="h-24 w-24 transition-transform hover:scale-105"
              alt="Power Apps logo"
            />
          </a>
          <a href="https://react.dev" target="_blank" rel="noreferrer noopener">
            <img
              src={reactLogo}
              className="h-24 w-24 transition-transform hover:scale-105 motion-safe:animate-[spin_20s_linear_infinite]"
              alt="React logo"
            />
          </a>
        </div>

        <h1 className="text-5xl leading-tight tracking-tight">Power + Code</h1>

        <h2>All Vehicles:</h2>
        {vehicles.map((vehicle) => <VehicleItem key={vehicle.id} vehicle={vehicle} onSelect={() => setSelectedVehicleId(vehicle.id)} />)}

        <p>Selected Vehicle ID: {selectedVehicleId || "Noch kein Fahrzeug ausgewählt"}</p>

        <Card>
          <CardContent className="flex flex-col items-center space-y-4">
            <Button variant="outline" onClick={() => setCount((c) => c + 1)}>
              count is {count}
            </Button>
            <p className="text-sm text-muted-foreground">
              Edit <code className="text-foreground">src/App.tsx</code> and save to test HMR
            </p>
          </CardContent>
        </Card>

        <div className="flex items-center justify-center gap-4">
          <Button variant="outline" onClick={() => toast.info("Hello from Power Apps!")}>
            !
          </Button>
          <ModeToggle />
        </div>

        <p className="text-muted-foreground text-sm">
          Click on the Power Apps and React logos to learn more
        </p>
      </div>
    </div>
  )
}