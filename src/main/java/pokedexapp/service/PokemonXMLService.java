package pokedexapp.service;

import java.io.File;
import java.util.List;
import javax.xml.bind.JAXBContext;
import javax.xml.bind.Marshaller;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import pokedexapp.dao.PokemonDAO;
import pokedexapp.model.PokedexXMLWrapper;
import pokedexapp.model.Pokemon;

public class PokemonXMLService {

    private final PokemonDAO pokemonDAO = new PokemonDAO();

    public void exportToXML() {
        try {
            List<Pokemon> pokemons = pokemonDAO.getAllPokemons();

            if (pokemons == null || pokemons.isEmpty()) {
                JOptionPane.showMessageDialog(null, "No Pokémons for export!");
                return;
            }

            PokedexXMLWrapper wrapper = new PokedexXMLWrapper();
            wrapper.setPokemons(pokemons);

            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Choose location for saving XML file");
            int result = chooser.showSaveDialog(null);
            if (result != JFileChooser.APPROVE_OPTION) {
                return;
            }

            File file = chooser.getSelectedFile();
            if (!file.getName().toLowerCase().endsWith(".xml")) {
                file = new File(file.getAbsolutePath() + ".xml");
            }

            JAXBContext context = JAXBContext.newInstance(PokedexXMLWrapper.class);
            Marshaller marshaller = context.createMarshaller();
            marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE);

            marshaller.marshal(wrapper, file);

            JOptionPane.showMessageDialog(null, "Successfully saved in: " + file.getAbsolutePath());

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error exporting to XML: " + e.getMessage());
        }
    }
}
