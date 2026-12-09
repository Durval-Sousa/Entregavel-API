package api.dto;

import java.util.LinkedHashMap;
import java.util.Map;

public class PaginacaoMeta {

    private int totalItems;
    private int itemsPerPage;
    private int currentPage;
    private int totalPages;
    private Map<String, String> links = new LinkedHashMap<>();

    public PaginacaoMeta() {}

    public PaginacaoMeta(int totalItems, int itemsPerPage, int currentPage, int totalPages) {
        this.totalItems = totalItems;
        this.itemsPerPage = itemsPerPage;
        this.currentPage = currentPage;
        this.totalPages = totalPages;
    }

    public int getTotalItems() { return totalItems; }
    public void setTotalItems(int totalItems) { this.totalItems = totalItems; }
    public int getItemsPerPage() { return itemsPerPage; }
    public void setItemsPerPage(int itemsPerPage) { this.itemsPerPage = itemsPerPage; }
    public int getCurrentPage() { return currentPage; }
    public void setCurrentPage(int currentPage) { this.currentPage = currentPage; }
    public int getTotalPages() { return totalPages; }
    public void setTotalPages(int totalPages) { this.totalPages = totalPages; }
    public Map<String, String> getLinks() { return links; }
    public void setLinks(Map<String, String> links) { this.links = links; }
    public void adicionarLink(String rel, String href) {
        this.links.put(rel, href);
    }
}
