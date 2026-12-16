import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
import type { PageResponseDTO } from '../../../shared/dtos/page.dto';
import type {
  CommentRequestDTO,
  CommentResponseDTO,
  PostLikeResponseDTO,
  PostReportRequestDTO,
  PostReportResponseDTO,
  PostRequestDTO,
  PostResponseDTO,
} from '../dtos/post.dto';

export interface ListPostsParams {
  authorId?: number;
  page?: number;
  size?: number;
}

@Injectable({ providedIn: 'root' })
export class PostService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = `${environment.apiUrl}/posts`;

  // lista postagens com filtros
  list(options: ListPostsParams = {}): Observable<PageResponseDTO<PostResponseDTO>> {
    let params = new HttpParams();

    if (options.authorId !== undefined) {
      params = params.set('authorId', options.authorId);
    }
    if (options.page !== undefined) {
      params = params.set('page', options.page);
    }
    if (options.size !== undefined) {
      params = params.set('size', options.size);
    }

    return this.http.get<PageResponseDTO<PostResponseDTO>>(this.apiUrl, { params });
  }

  // busca postagem por id
  findById(id: number): Observable<PostResponseDTO> {
    return this.http.get<PostResponseDTO>(`${this.apiUrl}/${id}`);
  }

  // cria nova postagem
  create(payload: PostRequestDTO): Observable<PostResponseDTO> {
    return this.http.post<PostResponseDTO>(this.apiUrl, payload);
  }

  // atualiza postagem existente
  update(id: number, payload: PostRequestDTO): Observable<PostResponseDTO> {
    return this.http.put<PostResponseDTO>(`${this.apiUrl}/${id}`, payload);
  }

  // exclui postagem por id
  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }

  // curte a postagem
  like(postId: number): Observable<PostLikeResponseDTO> {
    return this.http.post<PostLikeResponseDTO>(`${this.apiUrl}/${postId}/likes`, {});
  }

  // remove curtida da postagem
  unlike(postId: number): Observable<PostLikeResponseDTO> {
    return this.http.delete<PostLikeResponseDTO>(`${this.apiUrl}/${postId}/likes`);
  }

  // lista comentários da postagem
  listComments(postId: number): Observable<CommentResponseDTO[]> {
    return this.http.get<CommentResponseDTO[]>(`${this.apiUrl}/${postId}/comments`);
  }

  // adiciona comentário na postagem
  createComment(postId: number, payload: CommentRequestDTO): Observable<CommentResponseDTO> {
    return this.http.post<CommentResponseDTO>(`${this.apiUrl}/${postId}/comments`, payload);
  }

  // exclui comentário da postagem
  deleteComment(postId: number, commentId: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${postId}/comments/${commentId}`);
  }

  // denuncia a postagem
  report(postId: number, payload: PostReportRequestDTO): Observable<PostReportResponseDTO> {
    return this.http.post<PostReportResponseDTO>(`${this.apiUrl}/${postId}/reports`, payload);
  }
}
