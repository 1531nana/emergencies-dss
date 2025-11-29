"use client"

import { Dialog, DialogContent, DialogDescription, DialogHeader, DialogTitle } from "@/components/ui/dialog"
import { Card, CardContent } from "@/components/ui/card"
import type { Emergency } from "@/app/page"
import { Activity, Clock, TrendingUp, Users } from "lucide-react"

interface SystemStatusDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  emergencies: Emergency[]
  isSimulationActive: boolean
  systemStartTime: Date
}

export function SystemStatusDialog({
  open,
  onOpenChange,
  emergencies,
  isSimulationActive,
  systemStartTime,
}: SystemStatusDialogProps) {
  const stats = {
    total: emergencies.length,
    pending: emergencies.filter((e) => e.status === "pending").length,
    inProgress: emergencies.filter((e) => e.status === "in-progress").length,
    resolved: emergencies.filter((e) => e.status === "resolved").length,
    critical: emergencies.filter((e) => e.priority === "critical").length,
    urgent: emergencies.filter((e) => e.priority === "urgent").length,
    stable: emergencies.filter((e) => e.priority === "stable").length,
  }

  const uptime = Math.floor((Date.now() - systemStartTime.getTime()) / 1000)
  const hours = Math.floor(uptime / 3600)
  const minutes = Math.floor((uptime % 3600) / 60)
  const seconds = uptime % 60

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="sm:max-w-[600px]">
        <DialogHeader>
          <DialogTitle className="font-mono">Estado del Sistema</DialogTitle>
          <DialogDescription>Información detallada del sistema de emergencias</DialogDescription>
        </DialogHeader>

        <div className="space-y-4">
          <Card className="border-border/50 bg-muted/20">
            <CardContent className="p-4">
              <div className="flex items-center justify-between">
                <div className="flex items-center gap-2">
                  <Activity className="h-5 w-5 text-primary" />
                  <span className="font-medium">Estado de Simulación</span>
                </div>
                <div className="flex items-center gap-2">
                  <div
                    className={`h-2 w-2 rounded-full ${isSimulationActive ? "animate-pulse bg-green-500" : "bg-red-500"}`}
                  />
                  <span className="text-sm font-medium">{isSimulationActive ? "Activa" : "Desactivada"}</span>
                </div>
              </div>
            </CardContent>
          </Card>

          <Card className="border-border/50 bg-muted/20">
            <CardContent className="p-4">
              <div className="flex items-center justify-between">
                <div className="flex items-center gap-2">
                  <Clock className="h-5 w-5 text-primary" />
                  <span className="font-medium">Tiempo Activo</span>
                </div>
                <span className="font-mono text-sm font-medium">
                  {hours.toString().padStart(2, "0")}:{minutes.toString().padStart(2, "0")}:
                  {seconds.toString().padStart(2, "0")}
                </span>
              </div>
            </CardContent>
          </Card>

          <div className="space-y-2">
            <div className="flex items-center gap-2">
              <Users className="h-5 w-5 text-primary" />
              <h3 className="font-medium">Estadísticas de Emergencias</h3>
            </div>
            <div className="grid grid-cols-2 gap-3">
              <Card className="border-border/50 bg-muted/20">
                <CardContent className="p-3">
                  <p className="text-xs text-muted-foreground">Total Activas</p>
                  <p className="text-2xl font-bold text-foreground">{stats.total}</p>
                </CardContent>
              </Card>
              <Card className="border-border/50 bg-muted/20">
                <CardContent className="p-3">
                  <p className="text-xs text-muted-foreground">Pendientes</p>
                  <p className="text-2xl font-bold text-foreground">{stats.pending}</p>
                </CardContent>
              </Card>
              <Card className="border-border/50 bg-muted/20">
                <CardContent className="p-3">
                  <p className="text-xs text-muted-foreground">En Progreso</p>
                  <p className="text-2xl font-bold text-foreground">{stats.inProgress}</p>
                </CardContent>
              </Card>
              <Card className="border-border/50 bg-muted/20">
                <CardContent className="p-3">
                  <p className="text-xs text-muted-foreground">Resueltas</p>
                  <p className="text-2xl font-bold text-foreground">{stats.resolved}</p>
                </CardContent>
              </Card>
            </div>
          </div>

          <div className="space-y-2">
            <div className="flex items-center gap-2">
              <TrendingUp className="h-5 w-5 text-primary" />
              <h3 className="font-medium">Por Prioridad</h3>
            </div>
            <div className="grid grid-cols-3 gap-3">
              <Card className="border-critical/30 bg-critical/5">
                <CardContent className="p-3">
                  <p className="text-xs text-muted-foreground">Críticos</p>
                  <p className="text-2xl font-bold text-critical">{stats.critical}</p>
                </CardContent>
              </Card>
              <Card className="border-urgent/30 bg-urgent/5">
                <CardContent className="p-3">
                  <p className="text-xs text-muted-foreground">Urgentes</p>
                  <p className="text-2xl font-bold text-urgent">{stats.urgent}</p>
                </CardContent>
              </Card>
              <Card className="border-stable/30 bg-stable/5">
                <CardContent className="p-3">
                  <p className="text-xs text-muted-foreground">Estables</p>
                  <p className="text-2xl font-bold text-stable">{stats.stable}</p>
                </CardContent>
              </Card>
            </div>
          </div>
        </div>
      </DialogContent>
    </Dialog>
  )
}
