"use client"

import { Button } from "@/components/ui/button"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card"
import { Power, PowerOff, Plus, BarChart3 } from "lucide-react"

interface ControlPanelProps {
  isSimulationActive: boolean
  onToggleSimulation: () => void
  onOpenNewEmergency: () => void
  onOpenSystemStatus: () => void
}

export function ControlPanel({
  isSimulationActive,
  onToggleSimulation,
  onOpenNewEmergency,
  onOpenSystemStatus,
}: ControlPanelProps) {
  return (
    <Card className="border-border/50 bg-card">
      <CardHeader>
        <CardTitle className="font-mono text-lg">Panel de Control</CardTitle>
        <CardDescription>Gestión del sistema de emergencias</CardDescription>
      </CardHeader>
      <CardContent className="space-y-3">
        <Button onClick={onOpenNewEmergency} className="w-full justify-start gap-2" variant="default">
          <Plus className="h-4 w-4" />
          Reportar nueva emergencia manualmente
        </Button>

        <Button
          onClick={onToggleSimulation}
          className="w-full justify-start gap-2"
          variant={isSimulationActive ? "destructive" : "default"}
        >
          {isSimulationActive ? (
            <>
              <PowerOff className="h-4 w-4" />
              Desactivar simulación automática
            </>
          ) : (
            <>
              <Power className="h-4 w-4" />
              Activar simulación automática
            </>
          )}
        </Button>

        <Button onClick={onOpenSystemStatus} className="w-full justify-start gap-2 bg-transparent" variant="outline">
          <BarChart3 className="h-4 w-4" />
          Ver estado del sistema
        </Button>
      </CardContent>
    </Card>
  )
}
