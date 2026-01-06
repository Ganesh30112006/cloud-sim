package simulator.datacenter;

import simulator.host.Host;
import java.util.ArrayList;
import java.util.List;

public class Datacenter {

    private List<Host> hostList = new ArrayList<>();

    public void addHost(Host host) {
        hostList.add(host);
    }

    public List<Host> getHostList() {
        return hostList;
    }
}
