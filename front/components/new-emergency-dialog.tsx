"use client"

import type React from "react"

import { useState } from "react"
import { Button } from "@/components/ui/button"
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/components/ui/dialog"
import { Input } from "@/components/ui/input"
import { Label } from "@/components/ui/label"
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select"
import type { Priority } from "@/app/page"

interface NewEmergencyDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  onSubmit: (emergency: {
    patientName: string
    age: number
    condition: string
    priority: Priority
    location: string
  }) => void
}

export function NewEmergencyDialog({ open, onOpenChange, onSubmit }: NewEmergencyDialogProps) {
  const [formData, setFormData] = useState({
    patientName: "",
    age: "",
    condition: "",
    priority: "stable" as Priority,
    location: "",
  })

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault()
    onSubmit({
      ...formData,
      age: Number.parseInt(formData.age),
    })
    setFormData({
      patientName: "",
      age: "",
      condition: "",
      priority: "stable",
      location: "",
    })
    onOpenChange(false)
  }

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="sm:max-w-[500px]">
        <DialogHeader>
          <DialogTitle className="font-mono">Reportar Nueva Emergencia</DialogTitle>
          <DialogDescription>Ingrese los datos del paciente manualmente</DialogDescription>
        </DialogHeader>
        <form onSubmit={handleSubmit} className="space-y-4">
          <div className="space-y-2">
            <Label htmlFor="patientName">Nombre del Paciente</Label>
            <Input
              id="patientName"
              value={formData.patientName}
              onChange={(e) => setFormData({ ...formData, patientName: e.target.value })}
              placeholder="Juan Pérez"
              required
            />
          </div>

          <div className="space-y-2">
            <Label htmlFor="age">Edad</Label>
            <Input
              id="age"
              type="number"
              value={formData.age}
              onChange={(e) => setFormData({ ...formData, age: e.target.value })}
              placeholder="45"
              min="0"
              max="120"
              required
            />
          </div>

          <div className="space-y-2">
            <Label htmlFor="condition">Condición Médica</Label>
            <Input
              id="condition"
              value={formData.condition}
              onChange={(e) => setFormData({ ...formData, condition: e.target.value })}
              placeholder="Infarto agudo de miocardio"
              required
            />
          </div>

          <div className="space-y-2">
            <Label htmlFor="priority">Prioridad</Label>
            <Select
              value={formData.priority}
              onValueChange={(value: Priority) => setFormData({ ...formData, priority: value })}
            >
              <SelectTrigger id="priority">
                <SelectValue />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="critical">Crítico</SelectItem>
                <SelectItem value="urgent">Urgente</SelectItem>
                <SelectItem value="stable">Estable</SelectItem>
              </SelectContent>
            </Select>
          </div>

          <div className="space-y-2">
            <Label htmlFor="location">Ubicación</Label>
            <Input
              id="location"
              value={formData.location}
              onChange={(e) => setFormData({ ...formData, location: e.target.value })}
              placeholder="Sala de Urgencias A"
              required
            />
          </div>

          <DialogFooter>
            <Button type="button" variant="outline" onClick={() => onOpenChange(false)}>
              Cancelar
            </Button>
            <Button type="submit">Reportar Emergencia</Button>
          </DialogFooter>
        </form>
      </DialogContent>
    </Dialog>
  )
}
