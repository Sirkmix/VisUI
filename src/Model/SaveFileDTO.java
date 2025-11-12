package Model;

import java.util.List;

import Serial.COMPortDTO;
import VData.VDataDTO;
import VisUIController.VTab.VTabDTO;
import Widgets.DTO.WidgetDTOInterface;

public class SaveFileDTO {
    public List<VTabDTO> VTabs;
    public List<COMPortDTO> ComPorts;
    public List<VDataDTO> VDatas;
    public List<WidgetDTOInterface> Widgets;
}
