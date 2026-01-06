import { create } from 'zustand';
import type { TestConfiguration, SimulationResult, SimulationStatus } from '../types';
import { simulatorService } from '../services/simulatorService.ts';

interface SimulatorStore {
  configurations: TestConfiguration[];
  currentConfig: TestConfiguration | null;
  results: SimulationResult[];
  currentResult: SimulationResult | null;
  simulationStatus: SimulationStatus;
  
  // Configuration management
  setCurrentConfig: (config: TestConfiguration | null) => void;
  saveConfiguration: (config: TestConfiguration) => void;
  deleteConfiguration: (id: string) => void;
  loadConfigurations: () => void;
  
  // Simulation management
  startSimulation: (config: TestConfiguration) => Promise<void>;
  stopSimulation: () => void;
  updateSimulationProgress: (progress: number, phase: string) => void;
  
  // Results management
  loadResults: () => Promise<void>;
  setCurrentResult: (result: SimulationResult | null) => void;
  deleteResult: (id: string) => void;
}

/**
 * Simulator store for managing test configurations and results
 */
export const useSimulatorStore = create<SimulatorStore>((set, get) => ({
  configurations: [],
  currentConfig: null,
  results: [],
  currentResult: null,
  simulationStatus: {
    isRunning: false,
    progress: 0,
    currentPhase: 'Idle',
  },

  /**
   * Set the current configuration being edited/viewed
   */
  setCurrentConfig: (config) => {
    set({ currentConfig: config });
  },

  /**
   * Save a test configuration
   */
  saveConfiguration: (config) => {
    const configurations = get().configurations;
    const existingIndex = configurations.findIndex(c => c.id === config.id);
    
    if (existingIndex >= 0) {
      // Update existing
      const updated = [...configurations];
      updated[existingIndex] = config;
      set({ configurations: updated });
    } else {
      // Add new
      set({ configurations: [...configurations, config] });
    }
    
    // Save to localStorage
    localStorage.setItem('simulator_configs', JSON.stringify(get().configurations));
  },

  /**
   * Delete a configuration
   */
  deleteConfiguration: (id) => {
    const configurations = get().configurations.filter(c => c.id !== id);
    set({ configurations });
    localStorage.setItem('simulator_configs', JSON.stringify(configurations));
  },

  /**
   * Load saved configurations from localStorage
   */
  loadConfigurations: () => {
    const saved = localStorage.getItem('simulator_configs');
    if (saved) {
      try {
        const configurations = JSON.parse(saved);
        set({ configurations });
      } catch (error) {
        console.error('Failed to load configurations:', error);
      }
    }
  },

  /**
   * Start a simulation with given configuration
   */
  startSimulation: async (config) => {
    set({
      simulationStatus: {
        isRunning: true,
        progress: 0,
        currentPhase: 'Initializing',
      },
    });

    try {
      const result = await simulatorService.runSimulation(config);
      
      // Add result to history
      set((state) => ({
        results: [result, ...state.results],
        currentResult: result,
        simulationStatus: {
          isRunning: false,
          progress: 100,
          currentPhase: 'Completed',
        },
      }));
    } catch (error) {
      set({
        simulationStatus: {
          isRunning: false,
          progress: 0,
          currentPhase: 'Failed',
        },
      });
      throw error;
    }
  },

  /**
   * Stop running simulation
   */
  stopSimulation: () => {
    set({
      simulationStatus: {
        isRunning: false,
        progress: 0,
        currentPhase: 'Stopped',
      },
    });
  },

  /**
   * Update simulation progress
   */
  updateSimulationProgress: (progress, phase) => {
    set((state) => ({
      simulationStatus: {
        ...state.simulationStatus,
        progress,
        currentPhase: phase,
      },
    }));
  },

  /**
   * Load simulation results
   */
  loadResults: async () => {
    try {
      const results = await simulatorService.getResults();
      set({ results });
    } catch (error) {
      console.error('Failed to load results:', error);
    }
  },

  /**
   * Set current result being viewed
   */
  setCurrentResult: (result) => {
    set({ currentResult: result });
  },

  /**
   * Delete a simulation result
   */
  deleteResult: (id) => {
    set((state) => ({
      results: state.results.filter(r => r.id !== id),
    }));
  },
}));
