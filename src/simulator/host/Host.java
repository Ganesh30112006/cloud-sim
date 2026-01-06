package simulator.host;

import simulator.vm.VM;
import java.util.ArrayList;
import java.util.List;

public class Host {

    private int id;
    private List<VM> vmList = new ArrayList<>();

    public Host(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public void addVM(VM vm) {
        vmList.add(vm);
    }

    public List<VM> getVmList() {
        return vmList;
    }
}
