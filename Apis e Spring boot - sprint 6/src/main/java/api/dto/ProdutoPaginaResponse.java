package api.dto;

import java.util.List;

public class ProdutoPaginaResponse {

    private List<ProdutoResponseDTO> data;
    private PaginacaoMeta meta;

    public ProdutoPaginaResponse() {}

    public ProdutoPaginaResponse(List<ProdutoResponseDTO> data, PaginacaoMeta meta) {
        this.data = data;
        this.meta = meta;
    }

    public List<ProdutoResponseDTO> getData() { return data; }
    public void setData(List<ProdutoResponseDTO> data) { this.data = data; }
    public PaginacaoMeta getMeta() { return meta; }
    public void setMeta(PaginacaoMeta meta) { this.meta = meta; }
}